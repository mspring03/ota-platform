package com.ota.stay.accommodation.service;

import com.ota.stay.accommodation.domain.RatePolicy;
import com.ota.stay.accommodation.domain.Room;
import com.ota.stay.accommodation.dto.RatePolicyRequest;
import com.ota.stay.accommodation.dto.RatePolicyResponse;
import com.ota.stay.accommodation.repository.RatePolicyRepository;
import com.ota.stay.common.exception.BusinessException;
import com.ota.stay.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RatePolicyService {
    private final RatePolicyRepository ratePolicyRepository;
    private final RoomService roomService;

    @Transactional
    public RatePolicyResponse createRatePolicy(Long partnerId, Long roomId, RatePolicyRequest request) {
        Room room = roomService.getOwnedRoom(partnerId, roomId);
        RatePolicy ratePolicy = RatePolicy.builder()
                .room(room)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .dayOfWeek(request.getDayOfWeek())
                .basePrice(request.getBasePrice())
                .extraPersonPrice(request.getExtraPersonPrice())
                .build();
        return RatePolicyResponse.from(ratePolicyRepository.save(ratePolicy));
    }

    @Transactional
    public RatePolicyResponse updateRatePolicy(Long partnerId, Long ratePolicyId, RatePolicyRequest request) {
        RatePolicy ratePolicy = ratePolicyRepository.findById(ratePolicyId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND));
        roomService.getOwnedRoom(partnerId, ratePolicy.getRoom().getId());
        ratePolicy.update(request.getStartDate(), request.getEndDate(), request.getDayOfWeek(),
                request.getBasePrice(), request.getExtraPersonPrice());
        return RatePolicyResponse.from(ratePolicy);
    }

    public List<RatePolicy> getRatePolicies(Long roomId, LocalDate date) {
        return ratePolicyRepository.findByRoomIdAndDate(roomId, date);
    }

    public List<RatePolicy> getRatePolicies(Long roomId, LocalDate startDate, LocalDate endDate) {
        return ratePolicyRepository.findByRoomIdAndDateRange(roomId, startDate, endDate);
    }

    public BigDecimal getPriceForDate(List<RatePolicy> policies, LocalDate date) {
        return policies.stream()
                .filter(r -> !date.isBefore(r.getStartDate()) && !date.isAfter(r.getEndDate()))
                .findFirst()
                .map(RatePolicy::getBasePrice)
                .orElse(BigDecimal.ZERO);
    }
}
