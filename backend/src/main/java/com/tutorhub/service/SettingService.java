package com.tutorhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorhub.common.ResultCode;
import com.tutorhub.entity.SiteSetting;
import com.tutorhub.exception.BusinessException;
import com.tutorhub.mapper.SiteSettingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 站点宣传设置服务
 */
@Service
@RequiredArgsConstructor
public class SettingService {

    /** 允许在前台修改的配置键 */
    private static final Set<String> ALLOWED_KEYS =
            Set.of("brandName", "intro", "phone", "wechat", "qrCodeUrl");

    private static final Set<String> ALLOWED_EXT = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final SiteSettingMapper settingMapper;

    @Value("${file.upload-dir:./data/upload}")
    private String uploadDir;

    public Map<String, String> getMap() {
        Map<String, String> map = new HashMap<>();
        for (SiteSetting s : settingMapper.selectList(null)) {
            map.put(s.getSettingKey(), s.getSettingValue());
        }
        return map;
    }

    public void update(Map<String, String> values) {
        for (Map.Entry<String, String> e : values.entrySet()) {
            if (!ALLOWED_KEYS.contains(e.getKey())) {
                throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "不支持的配置项: " + e.getKey());
            }
            SiteSetting existing = settingMapper.selectOne(
                    new LambdaQueryWrapper<SiteSetting>().eq(SiteSetting::getSettingKey, e.getKey()));
            if (existing == null) {
                SiteSetting s = new SiteSetting();
                s.setSettingKey(e.getKey());
                s.setSettingValue(e.getValue());
                settingMapper.insert(s);
            } else {
                existing.setSettingValue(e.getValue());
                settingMapper.updateById(existing);
            }
        }
    }

    /** 保存图片（二维码/老师照片），返回可访问 URL */
    public String saveUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "文件为空");
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = original.contains(".")
                ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)
                : "";
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException(ResultCode.BAD_REQUEST.getCode(), "仅支持图片格式: " + ALLOWED_EXT);
        }
        String name = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(name).toFile());
        } catch (IOException e) {
            throw new BusinessException("文件保存失败: " + e.getMessage());
        }
        return "/uploads/" + name;
    }
}
