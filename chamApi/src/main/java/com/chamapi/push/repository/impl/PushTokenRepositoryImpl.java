package com.chamapi.push.repository.impl;

import com.chamapi.multilingual.entity.Language;
import com.chamapi.push.entity.PushToken;
import com.chamapi.push.enums.PushPlatform;
import com.chamapi.push.repository.query.PushTokenQueryRepository;
import com.querydsl.core.types.dsl.EnumPath;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.chamapi.push.entity.QPushToken.pushToken;

@RequiredArgsConstructor
public class PushTokenRepositoryImpl implements PushTokenQueryRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<PushToken> findAllByValue(String value) {
        return queryFactory
                .selectFrom(pushToken)
                .where(pushToken.value.eq(value))
                .fetch();
    }

    @Override
    public void deleteAllByValueIn(Collection<String> values) {
        if (values.isEmpty()) return;
        queryFactory
                .delete(pushToken)
                .where(pushToken.value.in(values))
                .execute();
    }

    @Override
    public List<PushToken> findAllDisasterEnabled() {
        return queryFactory
                .selectFrom(pushToken)
                .where(pushToken.disasterEnabled.isTrue())
                .fetch();
    }

    @Override
    public List<PushToken> findAllPersonalEnabledByMemberId(Long memberId) {
        return queryFactory
                .selectFrom(pushToken)
                .where(pushToken.memberId.eq(memberId), pushToken.personalEnabled.isTrue())
                .fetch();
    }

    @Override
    public List<PushToken> findAllPersonalEnabledByMemberIds(Collection<Long> memberIds) {
        if (memberIds.isEmpty()) return List.of();
        return queryFactory
                .selectFrom(pushToken)
                .where(pushToken.memberId.in(memberIds), pushToken.personalEnabled.isTrue())
                .fetch();
    }

    @Override
    public long countDevices() {
        return queryFactory
                .select(pushToken.value.countDistinct())
                .from(pushToken)
                .fetchOne();
    }

    @Override
    public long countDevicesActiveSince(LocalDateTime since) {
        return queryFactory
                .select(pushToken.value.countDistinct())
                .from(pushToken)
                .where(pushToken.lastActiveDate.goe(since))
                .fetchOne();
    }

    @Override
    public Map<PushPlatform, Long> countDevicesByPlatform() {
        return countDevicesBy(pushToken.platform);
    }

    @Override
    public Map<Language, Long> countDevicesByLanguage() {
        return countDevicesBy(pushToken.language);
    }

    @Override
    public List<LocalDateTime> findFirstRegisteredDatesSince(LocalDateTime since) {
        return queryFactory
                .select(pushToken.createDate.min())
                .from(pushToken)
                .groupBy(pushToken.value)
                .having(pushToken.createDate.min().goe(since))
                .fetch();
    }

    private <E extends Enum<E>> Map<E, Long> countDevicesBy(EnumPath<E> column) {
        return queryFactory
                .select(column, pushToken.value.countDistinct())
                .from(pushToken)
                .where(column.isNotNull())
                .groupBy(column)
                .fetch().stream()
                .collect(Collectors.toMap(row -> row.get(column), row -> row.get(1, Long.class)));
    }
}
