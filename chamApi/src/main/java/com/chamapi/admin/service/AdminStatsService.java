package com.chamapi.admin.service;

import com.chamapi.admin.dto.response.AdminUserStatsResponse;
import com.chamapi.admin.dto.response.AdminUserStatsResponse.DailyCount;
import com.chamapi.admin.dto.response.AdminUserStatsResponse.LabelCount;
import com.chamapi.member.repository.MemberRepository;
import com.chamapi.push.repository.PushTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminStatsService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final int MAX_DAYS = 365;

    private final PushTokenRepository pushTokenRepository;
    private final MemberRepository memberRepository;

    /** {@code days}는 일별 추이 기간(오늘 포함). 1~365로 자른다. */
    public AdminUserStatsResponse getUserStats(int days) {
        LocalDate today = LocalDate.now(KST);
        LocalDate from = today.minusDays(Math.clamp(days, 1, MAX_DAYS) - 1L);

        Map<LocalDate, Long> newDevices = countByDate(
                pushTokenRepository.findFirstRegisteredDatesSince(from.atStartOfDay()));
        Map<LocalDate, Long> newMembers = countByDate(
                memberRepository.findCreateDatesSince(from.atStartOfDay()));
        List<DailyCount> daily = from.datesUntil(today.plusDays(1))
                .map(date -> new DailyCount(date,
                        newDevices.getOrDefault(date, 0L),
                        newMembers.getOrDefault(date, 0L)))
                .toList();

        return new AdminUserStatsResponse(
                pushTokenRepository.countDevices(),
                pushTokenRepository.countDevicesActiveSince(today.atStartOfDay()),
                pushTokenRepository.countDevicesActiveSince(today.minusDays(6).atStartOfDay()),
                pushTokenRepository.countDevicesActiveSince(today.minusDays(29).atStartOfDay()),
                memberRepository.count(),
                toLabelCounts(pushTokenRepository.countDevicesByPlatform()),
                toLabelCounts(pushTokenRepository.countDevicesByLanguage()),
                daily);
    }

    /** 화면과 같은 숫자를 엑셀(xlsx)로. */
    public byte[] getUserStatsExcel(int days) {
        return UserStatsExcelWriter.write(getUserStats(days));
    }

    private static Map<LocalDate, Long> countByDate(List<LocalDateTime> dates) {
        return dates.stream()
                .map(LocalDateTime::toLocalDate)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }

    private static List<LabelCount> toLabelCounts(Map<? extends Enum<?>, Long> counts) {
        return counts.entrySet().stream()
                .map(entry -> new LabelCount(entry.getKey().name(), entry.getValue()))
                .sorted(Comparator.comparingLong(LabelCount::count).reversed())
                .toList();
    }
}
