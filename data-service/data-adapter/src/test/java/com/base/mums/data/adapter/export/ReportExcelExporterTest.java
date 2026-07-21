package com.base.mums.data.adapter.export;

import com.base.mums.data.app.dto.ReportDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReportExcelExporterTest {

    @Test
    void exportsStyledWorkbookWithSummaryFormulasAndTypedDetails() throws Exception {
        ReportExcelExporter exporter = new ReportExcelExporter(new ObjectMapper());
        List<ReportDTO> reports = List.of(
                report("2026-07-17", 2, "80.50", 3),
                report("2026-07-18", 3, "100.00", 4));

        byte[] bytes = exporter.export(
                LocalDate.of(2026, 7, 17),
                LocalDate.of(2026, 7, 18),
                reports);

        assertThat(bytes).startsWith((byte) 'P', (byte) 'K');
        try (XSSFWorkbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            var sheet = workbook.getSheet("运营报表");
            assertThat(sheet).isNotNull();
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("观澜博物馆运营报表");
            assertThat(sheet.getRow(4).getCell(1).getCellType()).isEqualTo(CellType.FORMULA);
            assertThat(sheet.getRow(4).getCell(1).getCellFormula()).isEqualTo("ROUND(SUM(C11:C12),2)");
            assertThat(sheet.getRow(10).getCell(0).getDateCellValue()).isNotNull();
            assertThat(sheet.getRow(10).getCell(1).getNumericCellValue()).isEqualTo(2);
            assertThat(sheet.getRow(10).getCell(2).getNumericCellValue()).isEqualTo(80.50);
            assertThat(new DataFormatter().formatCellValue(sheet.getRow(9).getCell(2))).isEqualTo("净营收（元）");
            assertThat(sheet.getPaneInformation()).isNotNull();
            assertThat(sheet.getCTWorksheet().isSetAutoFilter()).isTrue();
        }
    }

    private ReportDTO report(String date, long orders, String revenue, long visitors) {
        return ReportDTO.builder()
                .type("DAILY")
                .data("{\"visitors\":" + visitors + ",\"orders\":" + orders
                        + ",\"revenue\":" + revenue + ",\"reportDate\":\"" + date + "\"}")
                .generatedAt(LocalDateTime.now())
                .build();
    }
}
