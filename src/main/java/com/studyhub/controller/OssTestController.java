package com.studyhub.controller;

import com.studyhub.common.Result;
import com.studyhub.service.OssService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/oss")
public class OssTestController {

    private final OssService ossService;

    // 构造器注入
    public OssTestController(OssService ossService) {
        this.ossService = ossService;
    }

    /**
     * 测试 OSS 文件上传
     */
    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Result<String> upload(
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        String key = ossService.uploadFile(file);

        return new Result<>(
                200,
                "文件上传成功",
                key
        );
    }
    @GetMapping("/download-url")
    public Result<String> getDownloadUrl(
            @RequestParam("key") String key
    ) {

        String url = ossService.generateDownloadUrl(key);

        return new Result<>(
                200,
                "获取文件访问地址成功",
                url
        );
    }
}