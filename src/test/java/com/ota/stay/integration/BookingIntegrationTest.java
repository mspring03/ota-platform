package com.ota.stay.integration;

import com.ota.stay.accommodation.domain.*;
import com.ota.stay.accommodation.dto.*;
import com.ota.stay.accommodation.service.AccommodationService;
import com.ota.stay.accommodation.service.InventoryService;
import com.ota.stay.accommodation.service.RatePolicyService;
import com.ota.stay.accommodation.service.RoomService;
import com.ota.stay.booking.service.BookingService;
import com.ota.stay.booking.service.BookingService.BookingRequest;
import com.ota.stay.booking.service.BookingService.BookingResponse;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookingIntegrationTest {

    @Autowired private AccommodationService accommodationService;
    @Autowired private RoomService roomService;
    @Autowired private RatePolicyService ratePolicyService;
    @Autowired private InventoryService inventoryService;
    @Autowired private BookingService bookingService;
    @Autowired private MemberRepository memberRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private Long partnerId;
    private Long customerId;
    private Long accommodationId;
    private Long roomId;

    @BeforeEach
    void setUp() {
        Member partner = memberRepository.save(Member.builder()
                .email("partner@test.com")
                .password(passwordEncoder.encode("1234"))
                .name("파트너")
                .role(Role.PARTNER)
                .build());
        partnerId = partner.getId();

        Member customer = memberRepository.save(Member.builder()
                .email("customer@test.com")
                .password(passwordEncoder.encode("1234"))
                .name("고객")
                .role(Role.CUSTOMER)
                .build());
        customerId = customer.getId();

        AccommodationRequest accReq = new AccommodationRequest();
        setField(accReq, "name", "테스트호텔");
        setField(accReq, "type", AccommodationType.HOTEL);
        setField(accReq, "address", "서울시 강남구");
        AccommodationResponse acc = accommodationService.createAccommodation(partnerId, accReq);
        accommodationId = acc.getId();

        RoomRequest roomReq = new RoomRequest();
        setField(roomReq, "name", "디럭스");
        setField(roomReq, "capacity", 2);
        setField(roomReq, "maxCapacity", 3);
        RoomResponse room = roomService.createRoom(partnerId, accommodationId, roomReq);
        roomId = room.getId();

        RatePolicyRequest rateReq = new RatePolicyRequest();
        setField(rateReq, "startDate", LocalDate.of(2026, 4, 5));
        setField(rateReq, "endDate", LocalDate.of(2026, 4, 30));
        setField(rateReq, "basePrice", BigDecimal.valueOf(100000));
        setField(rateReq, "extraPersonPrice", BigDecimal.ZERO);
        ratePolicyService.createRatePolicy(partnerId, roomId, rateReq);

        for (int i = 5; i <= 7; i++) {
            InventoryRequest invReq = new InventoryRequest();
            setField(invReq, "date", LocalDate.of(2026, 4, i));
            setField(invReq, "totalCount", 3);
            inventoryService.createInventory(partnerId, roomId, invReq);
        }
    }

    @Test
    @DisplayName("예약 생성 시 재고가 차감된다")
    void bookingReducesInventory() {
        BookingRequest request = new BookingRequest(accommodationId, roomId,
                LocalDate.of(2026, 4, 5), LocalDate.of(2026, 4, 7), 2);

        BookingResponse response = bookingService.createBooking(customerId, request);

        assertThat(response.status().name()).isEqualTo("CONFIRMED");
        assertThat(response.totalPrice()).isEqualByComparingTo(BigDecimal.valueOf(200000));

        var inventories = inventoryService.getInventory(roomId,
                LocalDate.of(2026, 4, 5), LocalDate.of(2026, 4, 6));
        inventories.forEach(inv -> assertThat(inv.getAvailableCount()).isEqualTo(2));
    }

    @Test
    @DisplayName("예약 취소 시 재고가 복구된다")
    void cancelRestoresInventory() {
        BookingRequest request = new BookingRequest(accommodationId, roomId,
                LocalDate.of(2026, 4, 5), LocalDate.of(2026, 4, 7), 2);
        BookingResponse booking = bookingService.createBooking(customerId, request);

        bookingService.cancelBooking(customerId, booking.id());

        var inventories = inventoryService.getInventory(roomId,
                LocalDate.of(2026, 4, 5), LocalDate.of(2026, 4, 6));
        inventories.forEach(inv -> assertThat(inv.getAvailableCount()).isEqualTo(3));
    }

    @Test
    @DisplayName("동시에 여러 예약 요청이 들어와도 재고를 초과하지 않는다")
    void concurrentBookingDoesNotExceedInventory() throws InterruptedException {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        List<Boolean> results = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            executor.submit(() -> {
                try {
                    Member c = memberRepository.save(Member.builder()
                            .email("concurrent" + idx + "@test.com")
                            .password(passwordEncoder.encode("1234"))
                            .name("고객" + idx)
                            .role(Role.CUSTOMER)
                            .build());

                    BookingRequest request = new BookingRequest(accommodationId, roomId,
                            LocalDate.of(2026, 4, 5), LocalDate.of(2026, 4, 7), 2);
                    bookingService.createBooking(c.getId(), request);
                    results.add(true);
                } catch (BusinessException e) {
                    results.add(false);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        long successCount = results.stream().filter(r -> r).count();
        long failCount = results.stream().filter(r -> !r).count();

        assertThat(successCount).isEqualTo(3);
        assertThat(failCount).isEqualTo(7);

        var inventories = inventoryService.getInventory(roomId,
                LocalDate.of(2026, 4, 5), LocalDate.of(2026, 4, 6));
        inventories.forEach(inv -> assertThat(inv.getAvailableCount()).isEqualTo(0));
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
