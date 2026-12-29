package com.chamapi.admin.service;

import com.chamapi.admin.dto.response.AdminUserStatsResponse;
import com.chamapi.admin.dto.response.AdminUserStatsResponse.DailyCount;
import com.chamapi.admin.dto.response.AdminUserStatsResponse.LabelCount;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UserStatsExcelWriterTest {

    @DisplayName("요약·일별 추이·기기 구성 시트에 통계 숫자가 그대로 들어간다")
    @Test
    void test1() throws Exception {
        LocalDate today = LocalDate.of(2026, 12, 29);
        byte[] excel = UserStatsExcelWriter.write(new AdminUserStatsResponse(
                136, 1, 14, 40, 15,
                List.of(new LabelCount("IOS", 72), new LabelCount("ANDROID", 64)),
                List.of(new LabelCount("KO", 88)),
                List.of(new DailyCount(today.minusDays(1), 2, 0), new DailyCount(today, 3, 1))));

        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(excel))) {
            var summary = workbook.getSheet("요약");
            assertThat(summary.getRow(1).getCell(1).getStringCellValue()).isEqualTo("2026-12-29");
            assertThat(summary.getRow(5).getCell(1).getNumericCellValue()).isEqualTo(136);
            assertThat(summary.getRow(6).getCell(1).getNumericCellValue()).isEqualTo(15);

            var daily = workbook.getSheet("일별 추이");
            assertThat(daily.getLastRowNum()).isEqualTo(2);
            assertThat(daily.getRow(2).getCell(0).getStringCellValue()).isEqualTo("2026-12-29");
            assertThat(daily.getRow(2).getCell(1).getNumericCellValue()).isEqualTo(3);

            var breakdown = workbook.getSheet("기기 구성");
            assertThat(breakdown.getRow(2).getCell(1).getStringCellValue()).isEqualTo("안드로이드");
            assertThat(breakdown.getRow(3).getCell(2).getNumericCellValue()).isEqualTo(88);
        }
    }
}
