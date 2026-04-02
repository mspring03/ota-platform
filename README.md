# OTA 숙박 플랫폼

가상의 OTA 숙박 플랫폼 백엔드 시스템입니다.

## 실행 방법

```bash
docker-compose up -d
./gradlew bootRun
```

- PostgreSQL: localhost:5432
- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui/index.html

## 테스트

```bash
./gradlew test
```

### 주요 테스트

- **동시성 테스트**: 재고 3개 객실에 10개 동시 예약 → 3개 성공, 7개 실패
- **예약 흐름**: 예약 생성 → 재고 차감, 예약 취소 → 재고 복구
- **소유권 검증**: 다른 파트너의 숙소/객실 접근 시 예외
- **검색 필터**: 주소, 타입, 인원, 날짜, 가격 필터 동작 확인

## 기술 스택

| 항목 | 선택 |
|------|------|
| Language | Java 21 |
| Framework | Spring Boot 3.4 |
| Build | Gradle (Kotlin DSL) |
| DB | PostgreSQL 16 |
| ORM | JPA + Querydsl |
| API Client | Spring Cloud OpenFeign |
| Auth | Spring Security + JWT |
| Test | JUnit 5 + AssertJ |
| Infra | Docker Compose |

## 도메인 설계

### 도메인 구성

OTA 숙박 플랫폼을 다음 7개 도메인으로 분리했다.

| 도메인 | 역할 |
|--------|------|
| auth | 로그인, 토큰 리프레시 |
| member | 회원 관리 (CUSTOMER, PARTNER, ADMIN) |
| accommodation | 숙소/객실/요금/재고 관리 (Extranet) |
| search | 고객용 숙소 검색, 요금/재고 조회 |
| booking | 예약/취소, 동시성 제어 |
| supplier | 외부 Supplier 연동 |
| admin | 운영자 관리 |

### 도메인 간 의존 관계

```
auth → member
search → accommodation, supplier
booking → accommodation, supplier
supplier → accommodation
admin → accommodation, booking, member, supplier
```

- 서비스 간 직접 참조. 단일 모듈이므로 Facade 같은 추상화 없이 서비스를 직접 주입한다.
- 다른 도메인의 Repository는 직접 접근하지 않고 해당 도메인의 Service를 통해서만 접근한다.
- 도메인 간 상태 변경은 동기 호출, 후속 처리(알림/로그)는 Spring ApplicationEvent로 비동기 처리한다.

### DB 스키마 분리

도메인별 PostgreSQL 스키마를 분리하여 논리적 경계를 DB 레벨에서도 유지한다. 스키마 간 FK는 걸지 않고 ID 참조만 사용한다.

| 스키마 | 테이블 |
|--------|--------|
| auth | member |
| accommodation | accommodation, room, rate_policy, inventory |
| booking | booking |
| supplier | supplier_product |

## 핵심 기술 설계

### 동시성 제어

동일한 객실에 동시 예약 요청이 들어올 때, inventory 테이블에 비관적 락(SELECT FOR UPDATE)을 사용한다.

- inventory를 room과 분리하여 (room_id, date) 단위로 락을 잡는다. room 테이블을 잠그면 해당 객실의 모든 날짜가 블로킹되지만, inventory를 분리하면 특정 날짜 행만 잠글 수 있다.
- 체크인~체크아웃 기간의 모든 날짜를 하나의 트랜잭션에서 원자적으로 처리한다.
- 예약 취소 시에도 동일한 락으로 재고를 복구한다.
- 테스트: 재고 3개인 객실에 10개 동시 예약 요청 → 3개만 성공, 7개 실패 확인.

### 검색

Querydsl로 동적 쿼리를 구성한다. 모든 필터는 옵셔널이며 조합 가능하다.

| 필터 | 방식 |
|------|------|
| 주소 | LIKE 검색 |
| 숙소 타입 | enum 일치 |
| 인원수 | 수용 가능한 객실이 있는 숙소 (EXISTS 서브쿼리) |
| 체크인/체크아웃 | 해당 기간에 재고가 있는 숙소 (EXISTS 서브쿼리) |
| 가격 범위 | 요금이 범위 내인 숙소 (EXISTS 서브쿼리) |

객실 상세 조회 시 날짜별 요금과 재고를 반환한다. 자사 상품은 DB 조회, Supplier 상품은 실시간 API 호출이지만 응답 구조는 동일하다.

### Supplier 연동

#### 동기화: 콜백 방식

Supplier가 상품 변경 시 `POST /api/suppliers/{type}/callback`으로 알려주는 Push 방식.
- CREATED: 새 상품 등록 → accommodation에 기본 정보 저장 + supplier_product 매핑
- UPDATED: 숙소 정보 업데이트
- DELETED: 상품 삭제

처음에는 스케줄러로 주기적 Pull을 생각했으나, 실제 OTA에서는 Supplier가 변경을 알려주는 Push 방식이 일반적이라 콜백 구조로 변경했다.

#### 상세 조회: 실시간 API 호출

검색 목록에 필요한 기본 정보만 우리 DB에 저장하고, 고객이 숙소 상세를 보면 그때 Supplier API를 호출해서 객실/요금/재고를 실시간으로 가져온다. 전체를 동기화하면 실제 데이터와 차이가 생기기 때문이다.

#### 어댑터 패턴

Supplier마다 API 규격이 다르므로 공통 인터페이스(SupplierClient) + Supplier별 어댑터(SupplierAClientAdapter)로 구현한다. Feign Client가 각 Supplier API를 호출하고, 어댑터가 응답을 우리 공통 모델로 변환한다.

#### 예약 분기

숙소의 source 값(DIRECT / SUPPLIER)에 따라 예약 방식이 달라진다.
- DIRECT: 우리 DB의 inventory에서 비관적 락으로 재고 차감
- SUPPLIER: Supplier API로 예약 요청 → 성공/실패 응답

Supplier 상품은 재고가 우리에게 없으므로 동시성 제어의 책임이 Supplier에게 있다.

### 인증/인가

- Spring Security + JWT (stateless)
- 역할: CUSTOMER, PARTNER, ADMIN
- URL 패턴 기반 접근제어
- Security 설정은 common에, auth 도메인은 로그인/리프레시 API만 담당

### 이벤트 기반 아키텍처 (향후 계획)

현재는 도메인 간 통신을 서비스 직접 호출로 처리하고 있다. 향후 다음과 같은 이벤트 기반 처리를 도입할 수 있다.

- 예약 완료/취소 시 알림 발송, 로그 기록 등 후속 처리를 Spring ApplicationEvent로 비동기 처리
- 숙소 정보 변경 시 이벤트를 발행하여 검색 캐시 갱신
- 서비스 간 결합도가 높아지면 이벤트 브로커(Kafka 등)를 도입하여 도메인 간 비동기 통신으로 전환

단, 재고 차감 같은 정합성이 중요한 처리는 동기 호출을 유지하고, 실패해도 괜찮은 부수적인 처리에만 이벤트를 적용할 예정이다.

## API 목록

### Auth
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/auth/login` | 로그인 |
| POST | `/api/auth/refresh` | 토큰 리프레시 |

### Member
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/members/signup` | 회원가입 |
| GET | `/api/members/me` | 내 정보 |

### Accommodation (Extranet)
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/partner/accommodations` | 숙소 등록 |
| PUT | `/api/partner/accommodations/{id}` | 숙소 수정 |
| GET | `/api/partner/accommodations` | 내 숙소 목록 |
| GET | `/api/partner/accommodations/{id}` | 내 숙소 상세 |
| POST | `/api/partner/accommodations/{id}/rooms` | 객실 등록 |
| PUT | `/api/partner/rooms/{id}` | 객실 수정 |
| DELETE | `/api/partner/rooms/{id}` | 객실 삭제 |
| POST | `/api/partner/rooms/{id}/rates` | 요금 정책 등록 |
| PUT | `/api/partner/rates/{id}` | 요금 정책 수정 |
| POST | `/api/partner/rooms/{id}/inventory` | 재고 설정 |
| PUT | `/api/partner/inventory/{id}` | 재고 수정 |

### Search
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/search/accommodations` | 숙소 검색 |
| GET | `/api/search/accommodations/{id}` | 숙소 상세 |
| GET | `/api/search/accommodations/{id}/rooms` | 객실 날짜별 요금/재고 |

### Booking
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/bookings` | 예약 생성 |
| GET | `/api/bookings` | 내 예약 목록 |
| GET | `/api/bookings/{id}` | 예약 상세 |
| POST | `/api/bookings/{id}/cancel` | 예약 취소 |

### Supplier
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/suppliers/{type}/callback` | 상품 변경 콜백 |

### Admin
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/admin/accommodations` | 전체 숙소 |
| GET | `/api/admin/bookings` | 전체 예약 |
| GET | `/api/admin/members` | 회원 목록 |
| GET | `/api/admin/suppliers/{type}/products` | Supplier 상품 |
| GET | `/api/admin/dashboard` | 대시보드 통계 |

## AI 활용

- 설계 단계에서 브레인스토밍 용도로 활용 (도메인 분리, 기술 선택지 비교 등)
- 반복적인 코드 작성에 활용 (DTO, Controller, Repository 등)
- 테스트 코드 작성에 활용
- 설계 판단과 구조적 의사결정은 직접 수행
