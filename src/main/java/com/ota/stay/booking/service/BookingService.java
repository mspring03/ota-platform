package com.ota.stay.booking.service;

import com.ota.stay.accommodation.domain.*;
import com.ota.stay.accommodation.service.AccommodationService;
import com.ota.stay.accommodation.service.InventoryService;
import com.ota.stay.accommodation.service.RatePolicyService;
import com.ota.stay.booking.domain.Booking;
import com.ota.stay.booking.domain.BookingStatus;
import com.ota.stay.booking.repository.BookingRepository;
import com.ota.stay.common.exception.BusinessException;
import com.ota.stay.common.exception.ErrorCode;
import com.ota.stay.supplier.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final AccommodationService accommodationService;
    private final InventoryService inventoryService;
    private final RatePolicyService ratePolicyService;
    private final SupplierService supplierService;

    @Transactional
    public BookingResponse createBooking(Long customerId, BookingRequest request) {
        Accommodation accommodation = accommodationService.getAccommodation(request.accommodationId());

        if (accommodation.getSource() == AccommodationSource.SUPPLIER) {
            return createSupplierBooking(customerId, accommodation, request);
        }

        return createDirectBooking(customerId, accommodation, request);
    }

    private BookingResponse createDirectBooking(Long customerId, Accommodation accommodation, BookingRequest request) {
        List<Inventory> inventories = inventoryService.lockInventory(request.roomId(), request.checkIn(), request.checkOut());

        long nightCount = request.checkIn().until(request.checkOut()).getDays();
        if (inventories.size() < nightCount) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_INVENTORY);
        }

        for (Inventory inventory : inventories) {
            inventory.reserve();
        }

        List<RatePolicy> rates = ratePolicyService.getRatePolicies(request.roomId(), request.checkIn());
        BigDecimal totalPrice = rates.isEmpty()
                ? BigDecimal.ZERO
                : rates.get(0).getBasePrice().multiply(BigDecimal.valueOf(nightCount));

        Booking booking = Booking.builder()
                .customerId(customerId)
                .roomId(request.roomId())
                .accommodationId(request.accommodationId())
                .checkInDate(request.checkIn())
                .checkOutDate(request.checkOut())
                .guestCount(request.guestCount())
                .totalPrice(totalPrice)
                .build();

        booking = bookingRepository.save(booking);
        return BookingResponse.from(booking);
    }

    private BookingResponse createSupplierBooking(Long customerId, Accommodation accommodation, BookingRequest request) {
        boolean success = supplierService.book(
                accommodation.getId(), String.valueOf(request.roomId()),
                request.checkIn(), request.checkOut(), request.guestCount());

        if (!success) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_INVENTORY);
        }

        Booking booking = Booking.builder()
                .customerId(customerId)
                .roomId(request.roomId())
                .accommodationId(request.accommodationId())
                .checkInDate(request.checkIn())
                .checkOutDate(request.checkOut())
                .guestCount(request.guestCount())
                .totalPrice(BigDecimal.ZERO)
                .build();

        booking = bookingRepository.save(booking);
        return BookingResponse.from(booking);
    }

    @Transactional
    public BookingResponse cancelBooking(Long customerId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BOOKING_NOT_FOUND));

        if (!booking.getCustomerId().equals(customerId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }

        booking.cancel();

        Accommodation accommodation = accommodationService.getAccommodation(booking.getAccommodationId());
        if (accommodation.getSource() == AccommodationSource.DIRECT) {
            List<Inventory> inventories = inventoryService.lockInventory(
                    booking.getRoomId(), booking.getCheckInDate(), booking.getCheckOutDate());
            for (Inventory inventory : inventories) {
                inventory.cancelReservation();
            }
        }

        return BookingResponse.from(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(BookingResponse::from)
                .toList();
    }

    public long count() {
        return bookingRepository.count();
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(Long customerId) {
        return bookingRepository.findByCustomerId(customerId).stream()
                .map(BookingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long customerId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.BOOKING_NOT_FOUND));
        if (!booking.getCustomerId().equals(customerId)) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
        return BookingResponse.from(booking);
    }

    public record BookingRequest(
            Long accommodationId,
            Long roomId,
            LocalDate checkIn,
            LocalDate checkOut,
            int guestCount
    ) {}

    public record BookingResponse(
            Long id,
            Long customerId,
            Long roomId,
            Long accommodationId,
            LocalDate checkInDate,
            LocalDate checkOutDate,
            int guestCount,
            BigDecimal totalPrice,
            BookingStatus status
    ) {
        public static BookingResponse from(Booking booking) {
            return new BookingResponse(
                    booking.getId(), booking.getCustomerId(), booking.getRoomId(),
                    booking.getAccommodationId(), booking.getCheckInDate(), booking.getCheckOutDate(),
                    booking.getGuestCount(), booking.getTotalPrice(), booking.getStatus()
            );
        }
    }
}
