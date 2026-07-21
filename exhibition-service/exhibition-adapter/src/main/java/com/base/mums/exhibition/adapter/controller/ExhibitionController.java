package com.base.mums.exhibition.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.common.security.annotation.RequiresPermission;
import com.base.mums.exhibition.app.dto.*;
import com.base.mums.exhibition.app.service.ExhibitionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/exhibition")
public class ExhibitionController {

    private final ExhibitionService exhibitionService;

    /** 分页查询 */
    @GetMapping
    @RequiresPermission("exhibition:list")
    public Result<PageResult<ExhibitionDTO>> page(ExhibitionPageQuery query) {
        return Result.ok(exhibitionService.findPage(query));
    }

    /** 查询已发布的展览（观众端） */
    @GetMapping("/published")
    public Result<List<ExhibitionDTO>> published() {
        return Result.ok(exhibitionService.findPublished());
    }

    /** 详情 */
    @GetMapping("/{id}")
    public Result<ExhibitionDTO> detail(@PathVariable Long id) {
        return Result.ok(exhibitionService.findById(id));
    }

    /** 创建 */
    @PostMapping
    @RequiresPermission("exhibition:add")
    public Result<ExhibitionDTO> create(@RequestBody @Valid ExhibitionCreateCommand cmd) {
        return Result.ok(exhibitionService.create(cmd));
    }

    /** 编辑 */
    @PutMapping("/{id}")
    @RequiresPermission("exhibition:edit")
    public Result<ExhibitionDTO> update(@PathVariable Long id, @RequestBody @Valid ExhibitionUpdateCommand cmd) {
        cmd.setId(id);
        return Result.ok(exhibitionService.update(cmd));
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    @RequiresPermission("exhibition:delete")
    public Result<Void> delete(@PathVariable Long id) {
        exhibitionService.delete(id);
        return Result.ok();
    }

    /** 发布 */
    @PostMapping("/{id}/publish")
    @RequiresPermission("exhibition:publish")
    public Result<ExhibitionDTO> publish(@PathVariable Long id) {
        return Result.ok(exhibitionService.publish(id));
    }

    /** 关闭 */
    @PostMapping("/{id}/close")
    @RequiresPermission("exhibition:close")
    public Result<ExhibitionDTO> close(@PathVariable Long id) {
        return Result.ok(exhibitionService.close(id));
    }

    /** 重新开放 */
    @PostMapping("/{id}/reopen")
    @RequiresPermission("exhibition:reopen")
    public Result<ExhibitionDTO> reopen(@PathVariable Long id) {
        return Result.ok(exhibitionService.reopen(id));
    }
}
