package com.ota.stay.integration;

import com.ota.stay.accommodation.domain.AccommodationType;
import com.ota.stay.accommodation.dto.*;
import com.ota.stay.accommodation.service.AccommodationService;
import com.ota.stay.accommodation.service.InventoryService;
import com.ota.stay.accommodation.service.RatePolicyService;
import com.ota.stay.accommodation.service.RoomService;
import com.ota.stay.member.domain.Member;
import com.ota.stay.member.domain.Role;
import com.ota.stay.member.repository.MemberRepository;
import com.ota.stay.search.dto.RoomDetailResponse;
import com.ota.stay.search.dto.SearchRequest;
import com.ota.stay.search.dto.SearchResponse;
import com.ota.stay.search.service.SearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SearchIntegrationTest {

    @Autowired private AccommodationService accommodationService;
    @Autowired private RoomService roomService;
    @Autowired private RatePolicyService ratePolicyService;
    @Autowired private InventoryService inventoryService;
    @Autowired private SearchService searchService;
    @Autowired private MemberRepository memberRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Long partnerId;

    @BeforeEach
    void setUp() {
        partnerId = memberRepository.save(Member.builder()
                .email("partner@test.com").password(passwordEncoder.encode("1234"))
                .name("파트너").role(Role.PARTNER).build()).getId();

        createAccommodation("강남 호텔", AccommodationType.HOTEL, "서울시 강남구", 2, 3, 100000, 5);
        createAccommodation("해운대 리조트", AccommodationType.RESORT, "부산시 해운대구", 4, 6, 200000, 3);
        createAccommodation("제주 펜션", AccommodationType.PENSION, "제주시 애월읍", 2, 4, 80000, 0);
    }

    @Test
    @DisplayName("필터 없이 전체 검색하면 활성 숙소가 모두 나온다")
    void searchAll() {
        List<SearchResponse> results = searchService.search(new SearchRequest());
        assertThat(results).hasSize(3);
    }

    @Test
    @DisplayName("주소로 검색한다")
    void searchByAddress() {
        SearchRequest request = new SearchRequest();
        request.setAddress("강남");
        List<SearchResponse> results = searchService.search(request);
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).contains("강남");
    }

    @Test
    @DisplayName("타입으로 검색한다")
    void searchByType() {
        SearchRequest request = new SearchRequest();
        request.setType(AccommodationType.RESORT);
        List<SearchResponse> results = searchService.search(request);
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getType()).isEqualTo(AccommodationType.RESORT);
    }

    @Test
    @DisplayName("인원수로 검색하면 수용 가능한 숙소만 나온다")
    void searchByGuestCount() {
        SearchRequest request = new SearchRequest();
        request.setGuestCount(5);
        List<SearchResponse> results = searchService.search(request);
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).contains("해운대");
    }

    @Test
    @DisplayName("날짜로 검색하면 재고가 있는 숙소만 나온다")
    void searchByDate() {
        SearchRequest request = new SearchRequest();
        request.setCheckIn(LocalDate.of(2026, 4, 5));
        request.setCheckOut(LocalDate.of(2026, 4, 7));
        List<SearchResponse> results = searchService.search(request);
        assertThat(results).hasSize(2);
    }

    @Test
    @DisplayName("가격 범위로 검색한다")
    void searchByPrice() {
        SearchRequest request = new SearchRequest();
        request.setMaxPrice(BigDecimal.valueOf(100000));
        List<SearchResponse> results = searchService.search(request);
        assertThat(results).hasSize(2);
    }

    @Test
    @DisplayName("객실 상세 조회 시 날짜별 요금/재고가 나온다")
    void getRoomDetails() {
        List<RoomDetailResponse> rooms = searchService.getRoomDetails(1L,
                LocalDate.of(2026, 4, 5), LocalDate.of(2026, 4, 7));

        assertThat(rooms).hasSize(1);
        assertThat(rooms.get(0).getDailyRates()).hasSize(2);
        assertThat(rooms.get(0).getDailyRates().get(0).getPrice())
                .isEqualByComparingTo(BigDecimal.valueOf(100000));
    }

    private void createAccommodation(String name, AccommodationType type, String address,
                                      int capacity, int maxCapacity, int price, int inventory) {
        AccommodationRequest accReq = new AccommodationRequest();
        setField(accReq, "name", name);
        setField(accReq, "type", type);
        setField(accReq, "address", address);
        AccommodationResponse acc = accommodationService.createAccommodation(partnerId, accReq);

        RoomRequest roomReq = new RoomRequest();
        setField(roomReq, "name", name + " 객실");
        setField(roomReq, "capacity", capacity);
        setField(roomReq, "maxCapacity", maxCapacity);
        RoomResponse room = roomService.createRoom(partnerId, acc.getId(), roomReq);

        RatePolicyRequest rateReq = new RatePolicyRequest();
        setField(rateReq, "startDate", LocalDate.of(2026, 4, 1));
        setField(rateReq, "endDate", LocalDate.of(2026, 4, 30));
        setField(rateReq, "basePrice", BigDecimal.valueOf(price));
        setField(rateReq, "extraPersonPrice", BigDecimal.ZERO);
        ratePolicyService.createRatePolicy(partnerId, room.getId(), rateReq);

        if (inventory > 0) {
            for (int i = 5; i <= 7; i++) {
                InventoryRequest invReq = new InventoryRequest();
                setField(invReq, "date", LocalDate.of(2026, 4, i));
                setField(invReq, "totalCount", inventory);
                inventoryService.createInventory(partnerId, room.getId(), invReq);
            }
        }
    }

    private void setField(Object obj, String fieldName, Object value) {
        try {
            var field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
