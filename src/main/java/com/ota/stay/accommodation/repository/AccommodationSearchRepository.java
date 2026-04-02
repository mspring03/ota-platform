package com.ota.stay.accommodation.repository;

import com.ota.stay.accommodation.domain.*;
import com.ota.stay.search.dto.SearchRequest;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class AccommodationSearchRepository {
    private final JPAQueryFactory queryFactory;

    public List<Accommodation> search(SearchRequest request) {
        QAccommodation a = QAccommodation.accommodation;
        QRoom r = QRoom.room;
        QInventory i = QInventory.inventory;
        QRatePolicy rp = QRatePolicy.ratePolicy;

        BooleanBuilder builder = new BooleanBuilder();
        builder.and(a.status.eq(AccommodationStatus.ACTIVE));

        if (request.getAddress() != null) {
            builder.and(a.address.contains(request.getAddress()));
        }
        if (request.getType() != null) {
            builder.and(a.type.eq(request.getType()));
        }
        if (request.getGuestCount() != null) {
            builder.and(JPAExpressions.selectOne()
                    .from(r)
                    .where(r.accommodation.eq(a),
                            r.status.eq(AccommodationStatus.ACTIVE),
                            r.maxCapacity.goe(request.getGuestCount()))
                    .exists());
        }
        if (request.getCheckIn() != null && request.getCheckOut() != null) {
            builder.and(JPAExpressions.selectOne()
                    .from(i)
                    .where(i.room.accommodation.eq(a),
                            i.date.goe(request.getCheckIn()),
                            i.date.lt(request.getCheckOut()),
                            i.totalCount.subtract(i.reservedCount).gt(0))
                    .exists());
        }
        if (request.getMinPrice() != null || request.getMaxPrice() != null) {
            BooleanBuilder priceBuilder = new BooleanBuilder();
            priceBuilder.and(rp.room.accommodation.eq(a));
            if (request.getCheckIn() != null) {
                priceBuilder.and(rp.startDate.loe(request.getCheckIn()));
                priceBuilder.and(rp.endDate.goe(request.getCheckIn()));
            }
            if (request.getMinPrice() != null) {
                priceBuilder.and(rp.basePrice.goe(request.getMinPrice()));
            }
            if (request.getMaxPrice() != null) {
                priceBuilder.and(rp.basePrice.loe(request.getMaxPrice()));
            }
            builder.and(JPAExpressions.selectOne().from(rp).where(priceBuilder).exists());
        }

        return queryFactory.selectDistinct(a)
                .from(a)
                .where(builder)
                .fetch();
    }
}
