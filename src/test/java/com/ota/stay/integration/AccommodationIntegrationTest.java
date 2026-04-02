package com.ota.stay.integration;

import com.ota.stay.accommodation.domain.AccommodationType;
import com.ota.stay.accommodation.dto.*;
import com.ota.stay.accommodation.service.AccommodationService;
import com.ota.stay.accommodation.service.InventoryService;
import com.ota.stay.accommodation.service.RatePolicyService;
import com.ota.stay.accommodation.service.RoomService;
import com.ota.stay.common.exception.BusinessException;
import com.ota.stay.member.domain.Member;
import com.ota.stay.member.domain.Role;
import com.ota.stay.member.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AccommodationIntegrationTest {

    @Autowired private AccommodationService accommodationService;
    @Autowired private RoomService roomService;
    @Autowired private RatePolicyService ratePolicyService;
    @Autowired private InventoryService inventoryService;
    @Autowired private MemberRepository memberRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Long partnerId;
    private Long otherPartnerId;

    @BeforeEach
    void setUp() {
        partnerId = memberRepository.save(Member.builder()
                .email("partner@test.com").password(passwordEncoder.encode("1234"))
                .name("파트너").role(Role.PARTNER).build()).getId();

        otherPartnerId = memberRepository.save(Member.builder()
                .email("other@test.com").password(passwordEncoder.encode("1234"))
                .name("다른파트너").role(Role.PARTNER).build()).getId();
    }

    @Test
    @DisplayName("숙소를 등록하고 조회한다")
    void createAndGetAccommodation() {
        AccommodationRequest request = makeAccommodationRequest("테스트호텔", AccommodationType.HOTEL, "서울시 강남구");
        AccommodationResponse created = accommodationService.createAccommodation(partnerId, request);

        assertThat(created.getName()).isEqualTo("테스트호텔");
        assertThat(created.getSource().name()).isEqualTo("DIRECT");

        var list = accommodationService.getMyAccommodations(partnerId);
        assertThat(list).hasSize(1);
    }

    @Test
    @DisplayName("다른 파트너의 숙소를 수정하면 예외가 발생한다")
    void updateOtherPartnerAccommodationFails() {
        AccommodationResponse created = accommodationService.createAccommodation(partnerId,
                makeAccommodationRequest("호텔", AccommodationType.HOTEL, "서울"));

        assertThatThrownBy(() ->
                accommodationService.updateAccommodation(otherPartnerId, created.getId(),
                        makeAccommodationRequest("변경", AccommodationType.HOTEL, "서울")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("객실을 등록하고 요금과 재고를 설정한다")
    void createRoomWithRateAndInventory() {
        AccommodationResponse acc = accommodationService.createAccommodation(partnerId,
                makeAccommodationRequest("호텔", AccommodationType.HOTEL, "서울"));

        RoomResponse room = roomService.createRoom(partnerId, acc.getId(), makeRoomRequest("디럭스", 2, 3));
        assertThat(room.getName()).isEqualTo("디럭스");

        RatePolicyResponse rate = ratePolicyService.createRatePolicy(partnerId, room.getId(),
                makeRateRequest(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30), BigDecimal.valueOf(100000)));
        assertThat(rate.getBasePrice()).isEqualByComparingTo(BigDecimal.valueOf(100000));

        InventoryResponse inv = inventoryService.createInventory(partnerId, room.getId(),
                makeInventoryRequest(LocalDate.of(2026, 4, 5), 10));
        assertThat(inv.getAvailableCount()).isEqualTo(10);
    }

    @Test
    @DisplayName("다른 파트너의 객실에 재고를 설정하면 예외가 발생한다")
    void createInventoryForOtherPartnerFails() {
        AccommodationResponse acc = accommodationService.createAccommodation(partnerId,
                makeAccommodationRequest("호텔", AccommodationType.HOTEL, "서울"));
        RoomResponse room = roomService.createRoom(partnerId, acc.getId(), makeRoomRequest("디럭스", 2, 3));

        assertThatThrownBy(() ->
                inventoryService.createInventory(otherPartnerId, room.getId(),
                        makeInventoryRequest(LocalDate.of(2026, 4, 5), 10)))
                .isInstanceOf(BusinessException.class);
    }

    private AccommodationRequest makeAccommodationRequest(String name, AccommodationType type, String address) {
        AccommodationRequest req = new AccommodationRequest();
        setField(req, "name", name);
        setField(req, "type", type);
        setField(req, "address", address);
        return req;
    }

    private RoomRequest makeRoomRequest(String name, int capacity, int maxCapacity) {
        RoomRequest req = new RoomRequest();
        setField(req, "name", name);
        setField(req, "capacity", capacity);
        setField(req, "maxCapacity", maxCapacity);
        return req;
    }

    private RatePolicyRequest makeRateRequest(LocalDate start, LocalDate end, BigDecimal price) {
        RatePolicyRequest req = new RatePolicyRequest();
        setField(req, "startDate", start);
        setField(req, "endDate", end);
        setField(req, "basePrice", price);
        setField(req, "extraPersonPrice", BigDecimal.ZERO);
        return req;
    }

    private InventoryRequest makeInventoryRequest(LocalDate date, int count) {
        InventoryRequest req = new InventoryRequest();
        setField(req, "date", date);
        setField(req, "totalCount", count);
        return req;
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
