package com.ota.stay.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // Common
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 입력입니다"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "리소스를 찾을 수 없습니다"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류입니다"),

    // Auth
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다"),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "토큰이 만료되었습니다"),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "접근 권한이 없습니다"),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다"),

    // Accommodation
    ACCOMMODATION_NOT_FOUND(HttpStatus.NOT_FOUND, "숙소를 찾을 수 없습니다"),
    ROOM_NOT_FOUND(HttpStatus.NOT_FOUND, "객실을 찾을 수 없습니다"),
    NOT_ACCOMMODATION_OWNER(HttpStatus.FORBIDDEN, "해당 숙소의 소유자가 아닙니다"),

    // Booking
    INSUFFICIENT_INVENTORY(HttpStatus.CONFLICT, "재고가 부족합니다"),
    BOOKING_NOT_FOUND(HttpStatus.NOT_FOUND, "예약을 찾을 수 없습니다"),
    BOOKING_ALREADY_CANCELLED(HttpStatus.BAD_REQUEST, "이미 취소된 예약입니다"),

    // Supplier
    SUPPLIER_API_ERROR(HttpStatus.BAD_GATEWAY, "외부 공급사 API 호출에 실패했습니다"),
    SUPPLIER_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT, "외부 공급사 API 응답 시간 초과입니다");

    private final HttpStatus status;
    private final String message;
}
