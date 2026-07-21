package com.base.mums.reservation.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresPermission;
import com.base.mums.reservation.app.dto.TicketPriceConfigCreateCommand;
import com.base.mums.reservation.app.dto.TicketPriceConfigDTO;
import com.base.mums.reservation.app.dto.TicketPriceConfigUpdateCommand;
import com.base.mums.reservation.app.service.TicketPriceConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ticket-price")
public class TicketPriceController {

    private final TicketPriceConfigService configService;

    /** 查询某展览的票价配置 */
    @GetMapping("/exhibition/{exhibitionId}")
    public Result<List<TicketPriceConfigDTO>> findByExhibition(@PathVariable Long exhibitionId) {
        return Result.ok(configService.findByExhibition(exhibitionId, false));
    }

    /** 后台查询某展览的全部票价配置（含停用） */
    @GetMapping("/admin/exhibition/{exhibitionId}")
    @RequiresPermission("ticket:add")
    public Result<List<TicketPriceConfigDTO>> findAllByExhibition(@PathVariable Long exhibitionId) {
        return Result.ok(configService.findByExhibition(exhibitionId, true));
    }

    /** 创建票价 */
    @PostMapping
    @RequiresPermission("ticket:add")
    public Result<TicketPriceConfigDTO> create(@RequestBody @Valid TicketPriceConfigCreateCommand cmd) {
        return Result.ok(configService.create(cmd));
    }

    /** 编辑票价 */
    @PutMapping("/{id}")
    @RequiresPermission("ticket:edit")
    public Result<TicketPriceConfigDTO> update(@PathVariable Long id,
                                                @RequestBody @Valid TicketPriceConfigUpdateCommand cmd) {
        return Result.ok(configService.update(id, cmd));
    }

    /** 启用或停用票价 */
    @PutMapping("/{id}/status")
    @RequiresPermission("ticket:edit")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        configService.updateStatus(id, status);
        return Result.ok();
    }

    /** 删除票价 */
    @DeleteMapping("/{id}")
    @RequiresPermission("ticket:delete")
    public Result<Void> delete(@PathVariable Long id) {
        configService.delete(id);
        return Result.ok();
    }
}
