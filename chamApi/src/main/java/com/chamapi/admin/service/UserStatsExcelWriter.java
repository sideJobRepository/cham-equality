package com.chamapi.admin.service;

import com.chamapi.admin.dto.response.AdminUserStatsResponse;
import com.chamapi.admin.dto.response.AdminUserStatsResponse.DailyCount;
import com.chamapi.admin.dto.response.AdminUserStatsResponse.LabelCount;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;

/** 이용자 통계 화면의 숫자를 그대로 엑셀(요약·일별 추이·기기 구성 시트)로 만든다. */
final class UserStatsExcelWriter {

    private static final Map<String, String> LABELS = Map.of(
            "ANDROID", "안드로이드",
            "IOS", "iOS",
            "KO", "한국어",
            "EN", "영어",
            "ZH", "중국어",
            "JA", "일본어",
            "VI", "베트남어");

    private UserStatsExcelWriter() {
    }

    static byte[] write(AdminUserStatsResponse stats) {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle headerStyle = workbook.createCellStyle();
            Font bold = workbook.createFont();
            bold.setBold(true);
            headerStyle.setFont(bold);

            Sheet summary = createSheet(workbook, headerStyle, "요약", "항목", "수");
            addRow(summary, "기준일", stats.daily().getLast().date().toString());
            addRow(summary, "오늘 접속 기기", stats.activeToday());
            addRow(summary, "최근 7일 접속 기기", stats.active7Days());
            addRow(summary, "최근 30일 접속 기기", stats.active30Days());
            addRow(summary, "등록된 기기(중복 제외)", stats.totalDevices());
            addRow(summary, "회원", stats.totalMembers());

            Sheet daily = createSheet(workbook, headerStyle, "일별 추이", "날짜", "다운로드 수", "새 회원");
            for (DailyCount day : stats.daily()) {
                addRow(daily, day.date().toString(), day.newDevices(), day.newMembers());
            }

            Sheet breakdown = createSheet(workbook, headerStyle, "기기 구성", "구분", "항목", "기기 수");
            for (LabelCount item : stats.platforms()) {
                addRow(breakdown, "플랫폼", LABELS.getOrDefault(item.key(), item.key()), item.count());
            }
            for (LabelCount item : stats.languages()) {
                addRow(breakdown, "앱 언어", LABELS.getOrDefault(item.key(), item.key()), item.count());
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Sheet createSheet(Workbook workbook, CellStyle headerStyle, String name, String... headers) {
        Sheet sheet = workbook.createSheet(name);
        addRow(sheet, (Object[]) headers).forEach(cell -> cell.setCellStyle(headerStyle));
        sheet.createFreezePane(0, 1);
        // autoSizeColumn은 서버에 글꼴이 없으면 실패할 수 있어 너비를 고정한다.
        for (int column = 0; column < headers.length; column++) {
            sheet.setColumnWidth(column, 24 * 256);
        }
        return sheet;
    }

    private static Row addRow(Sheet sheet, Object... values) {
        Row row = sheet.createRow(sheet.getPhysicalNumberOfRows());
        for (int column = 0; column < values.length; column++) {
            if (values[column] instanceof Number number) {
                row.createCell(column).setCellValue(number.doubleValue());
            } else {
                row.createCell(column).setCellValue(String.valueOf(values[column]));
            }
        }
        return row;
    }
}
