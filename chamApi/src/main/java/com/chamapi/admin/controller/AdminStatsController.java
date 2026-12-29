package com.chamapi.admin.controller;

import com.chamapi.admin.dto.response.AdminUserStatsResponse;
import com.chamapi.admin.service.AdminStatsService;
import com.chamapi.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 관리자 통계.
 * {@code /api/admin/**}라 {@code AdminAuthInterceptor}가 {@code X-Admin-Password}를 요구한다.
 */
@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final AdminStatsService adminStatsService;

    /** 앱 이용자 통계. days는 일별 추이 기간(오늘 포함). */
    @GetMapping("/users")
    public ApiResponse<AdminUserStatsResponse> getUserStats(@RequestParam(defaultValue = "30") int days) {
        return ApiResponse.ok(adminStatsService.getUserStats(days));
    }

    /** 같은 통계를 엑셀로. 저장할 파일 이름은 화면이 정한다. */
    @GetMapping("/users/excel")
    public ResponseEntity<byte[]> downloadUserStatsExcel(@RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"user-stats.xlsx\"")
                .body(adminStatsService.getUserStatsExcel(days));
    }
}
