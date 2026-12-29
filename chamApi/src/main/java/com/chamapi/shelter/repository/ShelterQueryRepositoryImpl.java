package com.chamapi.shelter.repository;

import com.chamapi.shelter.dto.query.ShelterSearchCondition;
import com.chamapi.shelter.dto.response.ShelterPhotoSummaryResponse;
import com.chamapi.shelter.entity.Shelter;
import com.chamapi.shelter.entity.ShelterImage;
import com.chamapi.shelter.enums.ShelterType;
import com.querydsl.core.group.GroupBy;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

import static com.chamapi.shelter.entity.QPlace.*;
import static com.chamapi.shelter.entity.QRegion.*;
import static com.chamapi.shelter.entity.QShelter.*;
import static com.chamapi.shelter.entity.QShelterImage.*;
import static java.util.Objects.*;

@RequiredArgsConstructor
public class ShelterQueryRepositoryImpl implements ShelterQueryRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<Shelter> searchByCondition(ShelterSearchCondition condition) {
        return queryFactory
                .selectFrom(shelter)
                .leftJoin(shelter.place, place).fetchJoin()
                .leftJoin(place.region, region).fetchJoin()
                .where(shelterTypeAnyOf(condition.shelterTypes()))
                .fetch();
    }

    @Override
    public List<Shelter> findAllWithPlaceAndRegion() {
        return queryFactory
                .selectFrom(shelter)
                .leftJoin(shelter.place, place).fetchJoin()
                .leftJoin(place.region, region).fetchJoin()
                .fetch();
    }

    @Override
    public List<ShelterImage> findImagesByShelterId(Long shelterId) {
        return queryFactory
                .selectFrom(shelterImage)
                .where(shelterImage.shelterId.eq(shelterId)
                        .and(shelterImage.approved.isTrue()))
                .orderBy(shelterImage.id.asc())
                .fetch();
    }

    @Override
    public Map<Long, List<ShelterImage>> findImagesGroupedByShelterId(List<Long> shelterIds) {
        if (isNull(shelterIds) || shelterIds.isEmpty())
            return Map.of();

        return queryFactory
                .selectFrom(shelterImage)
                .where(shelterImage.shelterId.in(shelterIds)
                        .and(shelterImage.approved.isTrue()))
                .orderBy(shelterImage.id.asc())
                .transform(GroupBy.groupBy(shelterImage.shelterId).as(GroupBy.list(shelterImage)));
    }

    @Override
    public Page<ShelterPhotoSummaryResponse> searchSheltersWithPhotos(String keyword, Pageable pageable) {
        BooleanExpression keywordCondition = keywordMatches(keyword);
        List<ShelterPhotoSummaryResponse> content = queryFactory
                .select(Projections.constructor(ShelterPhotoSummaryResponse.class,
                        shelter.id,
                        shelter.name,
                        shelter.shelterType,
                        place.address,
                        shelterImage.count(),
                        shelterImage.createDate.max()))
                .from(shelterImage)
                .join(shelter).on(shelter.id.eq(shelterImage.shelterId))
                .leftJoin(shelter.place, place)
                .where(shelterImage.approved.isTrue(), keywordCondition)
                .groupBy(shelter.id, shelter.name, shelter.shelterType, place.address)
                .orderBy(shelterImage.createDate.max().desc(), shelter.id.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
        Long total = queryFactory
                .select(shelter.id.countDistinct())
                .from(shelterImage)
                .join(shelter).on(shelter.id.eq(shelterImage.shelterId))
                .leftJoin(shelter.place, place)
                .where(shelterImage.approved.isTrue(), keywordCondition)
                .fetchOne();
        return new PageImpl<>(content, pageable, total == null ? 0 : total);
    }

    private BooleanExpression keywordMatches(String keyword) {
        if (keyword == null || keyword.isBlank())
            return null;
        String trimmed = keyword.trim();
        return shelter.name.containsIgnoreCase(trimmed)
                .or(place.address.containsIgnoreCase(trimmed))
                .or(place.oldAddress.containsIgnoreCase(trimmed));
    }

    private BooleanExpression shelterTypeAnyOf(List<ShelterType> shelterTypes) {
        if (isNull(shelterTypes) || shelterTypes.isEmpty())
            return null;
        return shelter.shelterType.in(shelterTypes);
    }

}
