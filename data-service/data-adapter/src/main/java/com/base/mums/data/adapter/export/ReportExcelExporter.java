package com.base.mums.data.adapter.export;

import com.base.mums.data.app.dto.ReportDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReportExcelExporter {

    private static final byte[] DEEP_GREEN = new byte[]{18, 59, 58};
    private static final byte[] JADE = new byte[]{23, 107, 104};
    private static final byte[] RICE_PAPER = new byte[]{(byte) 242, (byte) 245, (byte) 239};
    private static final byte[] GOLD = new byte[]{(byte) 210, (byte) 154, 66};

    private final ObjectMapper objectMapper;

    public byte[] export(LocalDate startDate, LocalDate endDate, List<ReportDTO> reports) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("运营报表");
            sheet.setDisplayGridlines(false);
            sheet.createFreezePane(0, 10);
            configurePrint(sheet);

            CellStyle titleStyle = titleStyle(workbook);
            CellStyle subtitleStyle = subtitleStyle(workbook);
            CellStyle sectionStyle = sectionStyle(workbook);
            CellStyle labelStyle = labelStyle(workbook);
            CellStyle valueStyle = valueStyle(workbook);
            CellStyle currencyStyle = currencyStyle(workbook);
            CellStyle headerStyle = headerStyle(workbook);
            CellStyle dateStyle = dateStyle(workbook);
            CellStyle integerStyle = integerStyle(workbook);
            CellStyle detailCurrencyStyle = detailCurrencyStyle(workbook);

            mergeAndWrite(sheet, 0, 0, 3, "观澜博物馆运营报表", titleStyle);
            mergeAndWrite(sheet, 1, 0, 3,
                    "统计周期：" + startDate + " 至 " + endDate + "    导出时间："
                            + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    subtitleStyle);
            mergeAndWrite(sheet, 3, 0, 3, "周期汇总", sectionStyle);

            int firstDataRow = 10;
            int lastDataRow = firstDataRow + Math.max(reports.size(), 1) - 1;
            writeSummaryRow(sheet, 4, "累计营收", "ROUND(SUM(C" + (firstDataRow + 1) + ":C" + (lastDataRow + 1) + "),2)", labelStyle, currencyStyle);
            writeSummaryRow(sheet, 5, "订单总数", "SUM(B" + (firstDataRow + 1) + ":B" + (lastDataRow + 1) + ")", labelStyle, valueStyle);
            writeSummaryRow(sheet, 6, "访客总数", "SUM(D" + (firstDataRow + 1) + ":D" + (lastDataRow + 1) + ")", labelStyle, valueStyle);
            writeSummaryRow(sheet, 7, "日均营收", "ROUND(IFERROR(AVERAGE(C" + (firstDataRow + 1) + ":C" + (lastDataRow + 1) + "),0),2)", labelStyle, currencyStyle);

            Row detailTitle = sheet.createRow(8);
            detailTitle.setHeightInPoints(28);
            Cell title = detailTitle.createCell(0);
            title.setCellValue("每日明细");
            title.setCellStyle(sectionStyle);
            sheet.addMergedRegion(new CellRangeAddress(8, 8, 0, 3));

            Row header = sheet.createRow(9);
            header.setHeightInPoints(26);
            String[] headers = {"日期", "订单数（单）", "净营收（元）", "核销访客（人）"};
            for (int column = 0; column < headers.length; column++) {
                Cell cell = header.createCell(column);
                cell.setCellValue(headers[column]);
                cell.setCellStyle(headerStyle);
            }

            for (int index = 0; index < reports.size(); index++) {
                DailyRow daily = parse(reports.get(index));
                Row row = sheet.createRow(firstDataRow + index);
                row.setHeightInPoints(23);
                Cell date = row.createCell(0);
                date.setCellValue(Date.from(daily.date().atStartOfDay(ZoneId.systemDefault()).toInstant()));
                date.setCellStyle(dateStyle);
                Cell orders = row.createCell(1);
                orders.setCellValue(daily.orders());
                orders.setCellStyle(integerStyle);
                Cell revenue = row.createCell(2);
                revenue.setCellValue(daily.revenue().doubleValue());
                revenue.setCellStyle(detailCurrencyStyle);
                Cell visitors = row.createCell(3);
                visitors.setCellValue(daily.visitors());
                visitors.setCellStyle(integerStyle);
            }

            if (reports.isEmpty()) {
                Row row = sheet.createRow(firstDataRow);
                row.createCell(0).setCellValue("所选周期暂无数据");
                sheet.addMergedRegion(new CellRangeAddress(firstDataRow, firstDataRow, 0, 3));
            }

            sheet.setAutoFilter(new CellRangeAddress(9, Math.max(10, firstDataRow + reports.size() - 1), 0, 3));
            sheet.setColumnWidth(0, 18 * 256);
            sheet.setColumnWidth(1, 18 * 256);
            sheet.setColumnWidth(2, 20 * 256);
            sheet.setColumnWidth(3, 20 * 256);
            workbook.setForceFormulaRecalculation(true);
            workbook.getCreationHelper().createFormulaEvaluator().evaluateAll();
            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Excel报表生成失败", exception);
        }
    }

    private DailyRow parse(ReportDTO report) throws IOException {
        JsonNode data = objectMapper.readTree(report.getData());
        return new DailyRow(
                LocalDate.parse(data.path("reportDate").asText()),
                data.path("orders").asLong(),
                data.path("revenue").decimalValue(),
                data.path("visitors").asLong());
    }

    private void configurePrint(Sheet sheet) {
        sheet.getPrintSetup().setLandscape(true);
        sheet.getPrintSetup().setFitWidth((short) 1);
        sheet.getPrintSetup().setFitHeight((short) 0);
        sheet.setFitToPage(true);
        sheet.setRepeatingRows(CellRangeAddress.valueOf("10:10"));
        sheet.getHeader().setCenter("观澜博物馆 · 运营数据报表");
        sheet.getFooter().setCenter("第 &P 页 / 共 &N 页");
    }

    private void mergeAndWrite(Sheet sheet, int rowIndex, int firstColumn, int lastColumn, String value, CellStyle style) {
        Row row = sheet.createRow(rowIndex);
        row.setHeightInPoints(rowIndex == 0 ? 38 : 25);
        Cell cell = row.createCell(firstColumn);
        cell.setCellValue(value);
        cell.setCellStyle(style);
        sheet.addMergedRegion(new CellRangeAddress(rowIndex, rowIndex, firstColumn, lastColumn));
    }

    private void writeSummaryRow(Sheet sheet, int rowIndex, String label, String formula,
                                 CellStyle labelStyle, CellStyle valueStyle) {
        Row row = sheet.createRow(rowIndex);
        row.setHeightInPoints(24);
        Cell labelCell = row.createCell(0);
        labelCell.setCellValue(label);
        labelCell.setCellStyle(labelStyle);
        Cell valueCell = row.createCell(1);
        valueCell.setCellFormula(formula);
        valueCell.setCellStyle(valueStyle);
        sheet.addMergedRegion(new CellRangeAddress(rowIndex, rowIndex, 1, 3));
    }

    private CellStyle titleStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(DEEP_GREEN, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        Font font = workbook.createFont();
        font.setFontName("Microsoft YaHei");
        font.setFontHeightInPoints((short) 20);
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        return style;
    }

    private CellStyle subtitleStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(RICE_PAPER, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        Font font = workbook.createFont();
        font.setFontName("Microsoft YaHei");
        font.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setFont(font);
        return style;
    }

    private CellStyle sectionStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(JADE, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        Font font = workbook.createFont();
        font.setFontName("Microsoft YaHei");
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        return style;
    }

    private CellStyle labelStyle(XSSFWorkbook workbook) {
        CellStyle style = baseBodyStyle(workbook);
        Font font = workbook.createFont();
        font.setFontName("Microsoft YaHei");
        font.setBold(true);
        font.setColor(IndexedColors.DARK_GREEN.getIndex());
        style.setFont(font);
        return style;
    }

    private CellStyle valueStyle(XSSFWorkbook workbook) {
        CellStyle style = baseBodyStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
        return style;
    }

    private CellStyle currencyStyle(XSSFWorkbook workbook) {
        CellStyle style = baseBodyStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("\"¥\"#,##0.00"));
        return style;
    }

    private CellStyle headerStyle(XSSFWorkbook workbook) {
        XSSFCellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(GOLD, null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        border(style);
        Font font = workbook.createFont();
        font.setFontName("Microsoft YaHei");
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        return style;
    }

    private CellStyle dateStyle(XSSFWorkbook workbook) {
        CellStyle style = baseBodyStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("yyyy-mm-dd"));
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private CellStyle integerStyle(XSSFWorkbook workbook) {
        CellStyle style = baseBodyStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("#,##0"));
        style.setAlignment(HorizontalAlignment.RIGHT);
        return style;
    }

    private CellStyle detailCurrencyStyle(XSSFWorkbook workbook) {
        CellStyle style = baseBodyStyle(workbook);
        style.setDataFormat(workbook.createDataFormat().getFormat("\"¥\"#,##0.00"));
        style.setAlignment(HorizontalAlignment.RIGHT);
        return style;
    }

    private CellStyle baseBodyStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        border(style);
        Font font = workbook.createFont();
        font.setFontName("Microsoft YaHei");
        font.setColor(IndexedColors.DARK_GREEN.getIndex());
        style.setFont(font);
        return style;
    }

    private void border(CellStyle style) {
        style.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setBorderBottom(BorderStyle.THIN);
    }

    private record DailyRow(LocalDate date, long orders, BigDecimal revenue, long visitors) {}
}
