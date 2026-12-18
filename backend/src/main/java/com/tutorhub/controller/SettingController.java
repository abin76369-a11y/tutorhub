package com.tutorhub.controller;

import com.tutorhub.common.R;
import com.tutorhub.security.AdminRequired;
import com.tutorhub.service.SettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 站点宣传设置（管理员）
 */
@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
@AdminRequired
public class SettingController {

    private final SettingService settingService;

    @GetMapping
    public R<Map<String, String>> get() {
        return R.ok(settingService.getMap());
    }

    @PutMapping
    public R<Void> update(@RequestBody Map<String, String> values) {
        settingService.update(values);
        return R.ok();
    }

    /** 上传图片（二维码/老师照片），返回可访问 URL */
    @PostMapping("/upload")
    public R<String> upload(@RequestParam("file") MultipartFile file) {
        return R.ok(settingService.saveUpload(file));
    }
}
