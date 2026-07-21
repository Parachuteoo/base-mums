package com.base.mums.commonsvc.adapter.controller;

import com.base.mums.common.core.result.Result;
import com.base.mums.commonsvc.app.dto.FileUploadResultDTO;
import com.base.mums.commonsvc.app.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public Result<FileUploadResultDTO> upload(@RequestParam("file") MultipartFile file,
                                               @RequestParam(value = "uploaderId", required = false) Long uploaderId) {
        FileUploadResultDTO result = fileService.upload(file, uploaderId);
        return Result.ok(result);
    }

    @GetMapping("/{id}")
    public Result<FileUploadResultDTO> getById(@PathVariable Long id) {
        FileUploadResultDTO result = fileService.getById(id);
        return Result.ok(result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        fileService.delete(id);
        return Result.ok();
    }
}
