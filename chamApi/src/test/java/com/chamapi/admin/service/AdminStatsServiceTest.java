package com.chamapi.admin.service;

import com.chamapi.RepositoryAndServiceTestSupport;
import com.chamapi.admin.dto.response.AdminUserStatsResponse;
import com.chamapi.admin.dto.response.AdminUserStatsResponse.LabelCount;
import com.chamapi.multilingual.entity.Language;
import com.chamapi.push.entity.PushToken;
import com.chamapi.push.enums.PushPlatform;
import com.chamapi.push.repository.PushTokenRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** 실제 DB에 이미 있는 기기가 섞이므로 저장 전후의 차이로 확인한다. */
@Transactional
class AdminStatsServiceTest extends RepositoryAndServiceTestSupport {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    @Autowired
    private AdminStatsService adminStatsService;

    @Autowired
    private PushTokenRepository pushTokenRepository;

    @DisplayName("접속 시각에 따라 오늘·7일·30일 기기를 세고, 같은 토큰이 두 행이어도 한 대로 센다")
    @Test
    void test1() {
        AdminUserStatsResponse before = adminStatsService.getUserStats(7);
        LocalDateTime startOfToday = LocalDate.now(KST).atStartOfDay();

        save("stats-today", startOfToday);
        save("stats-today", startOfToday);
        save("stats-6-days", startOfToday.minusDays(6));
        save("stats-7-days", startOfToday.minusDays(7));
        save("stats-30-days", startOfToday.minusDays(30));
        pushTokenRepository.flush();

        AdminUserStatsResponse after = adminStatsService.getUserStats(7);
        assertThat(after.totalDevices() - before.totalDevices()).isEqualTo(4);
        assertThat(after.activeToday() - before.activeToday()).isEqualTo(1);
        assertThat(after.active7Days() - before.active7Days()).isEqualTo(2);
        assertThat(after.active30Days() - before.active30Days()).isEqualTo(3);
        assertThat(count(after.platforms(), "IOS") - count(before.platforms(), "IOS")).isEqualTo(4);
        assertThat(count(after.languages(), "VI") - count(before.languages(), "VI")).isEqualTo(4);
        assertThat(after.daily().getLast().newDevices() - before.daily().getLast().newDevices()).isEqualTo(4);
    }

    @DisplayName("일별 추이는 오늘까지 빈 날 없이 이어지고 기간은 1~365일로 잘린다")
    @Test
    void test2() {
        LocalDate today = LocalDate.now(KST);

        AdminUserStatsResponse week = adminStatsService.getUserStats(7);
        assertThat(week.daily()).hasSize(7);
        assertThat(week.daily().getFirst().date()).isEqualTo(today.minusDays(6));
        assertThat(week.daily().getLast().date()).isEqualTo(today);

        assertThat(adminStatsService.getUserStats(0).daily()).hasSize(1);
        assertThat(adminStatsService.getUserStats(9999).daily()).hasSize(365);
    }

    private void save(String value, LocalDateTime lastActiveDate) {
        pushTokenRepository.save(PushToken.builder()
                .value(value)
                .platform(PushPlatform.IOS)
                .language(Language.VI)
                .lastActiveDate(lastActiveDate)
                .build());
    }

    private static long count(List<LabelCount> counts, String key) {
        return counts.stream().filter(item -> item.key().equals(key)).mapToLong(LabelCount::count).sum();
    }
}
