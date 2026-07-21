package com.base.mums.data.adapter.controller;

import com.base.mums.common.core.exception.BusinessException;
import com.base.mums.common.core.result.ResultCode;
import com.base.mums.common.security.annotation.RequiresPermission;
import com.base.mums.data.adapter.export.ReportExcelExporter;
import com.base.mums.data.app.dto.ReportDTO;
import com.base.mums.data.app.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final ReportExcelExporter reportExcelExporter;

    @GetMapping("/daily")
    @RequiresPermission("report:view")
    public ReportDTO getDailyReport(@RequestParam(required = false) LocalDate date) {
        return reportService.generateDailyReport(date == null ? LocalDate.now() : date);
    }

    @GetMapping("/revenue")
    @RequiresPermission("report:view")
    public ReportDTO getRevenueReport() {
        return reportService.getRevenueReport();
    }

    @GetMapping(value = "/export", produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    @RequiresPermission("report:view")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "结束日期不能早于开始日期");
        }
        long days = endDate.toEpochDay() - startDate.toEpochDay() + 1;
        if (days > 31) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "单次最多导出31天数据");
        }

        List<ReportDTO> reports = Stream.iterate(startDate, date -> !date.isAfter(endDate), date -> date.plusDays(1))
                .map(reportService::generateDailyReport)
                .toList();
        byte[] workbook = reportExcelExporter.export(startDate, endDate, reports);
        String filename = "观澜博物馆运营报表-" + startDate + "-" + endDate + ".xlsx";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(filename, StandardCharsets.UTF_8)
                .build());
        headers.setContentLength(workbook.length);
        return ResponseEntity.ok().headers(headers).body(workbook);
    }
}
