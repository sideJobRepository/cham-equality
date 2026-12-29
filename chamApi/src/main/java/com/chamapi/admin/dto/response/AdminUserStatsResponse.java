package com.chamapi.admin.dto.response;

import java.time.LocalDate;
import java.util.List;

/**
 * 앱 이용자 통계. 기기 수는 {@code PUSH_TOKEN} 기준이라 스토어의 누적 다운로드 수와 다르다
 * (삭제된 기기는 푸시 발송 때 무효 토큰으로 정리돼 빠진다).
 */
public record AdminUserStatsResponse(
        long totalDevices,
        // 오늘(KST) / 오늘 포함 최근 7일 / 30일 안에 앱을 켠 기기
        long activeToday,
        long active7Days,
        long active30Days,
        long totalMembers,
        List<LabelCount> platforms,
        List<LabelCount> languages,
        // 오래된 날부터 오늘까지. 기록이 없는 날도 0으로 채운다.
        List<DailyCount> daily
) {
    /** {@code key}는 enum 이름(ANDROID, KO …). */
    public record LabelCount(String key, long count) {
    }

    public record DailyCount(LocalDate date, long newDevices, long newMembers) {
    }
}
