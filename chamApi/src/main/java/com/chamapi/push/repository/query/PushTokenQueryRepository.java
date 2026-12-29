package com.chamapi.push.repository.query;

import com.chamapi.multilingual.entity.Language;
import com.chamapi.push.entity.PushToken;
import com.chamapi.push.enums.PushPlatform;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface PushTokenQueryRepository {

    /** UNIQUE 제약이 없어 같은 토큰이 여러 행일 수 있다. */
    List<PushToken> findAllByValue(String value);

    void deleteAllByValueIn(Collection<String> values);

    /** 재난문자 알림을 켠 기기. */
    List<PushToken> findAllDisasterEnabled();

    /** 회원의 기기 중 개인 알림을 켠 것. */
    List<PushToken> findAllPersonalEnabledByMemberId(Long memberId);

    List<PushToken> findAllPersonalEnabledByMemberIds(Collection<Long> memberIds);

    // 아래는 이용자 통계용. 같은 토큰이 여러 행이어도 기기 한 대로 센다.

    long countDevices();

    /** since 이후 앱을 켠 기기 수. */
    long countDevicesActiveSince(LocalDateTime since);

    Map<PushPlatform, Long> countDevicesByPlatform();

    Map<Language, Long> countDevicesByLanguage();

    /** 기기별 첫 등록 시각 중 since 이후인 것(기기당 하나). */
    List<LocalDateTime> findFirstRegisteredDatesSince(LocalDateTime since);
}
