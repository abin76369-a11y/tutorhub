package com.tutorhub.controller;

import com.tutorhub.common.R;
import com.tutorhub.dto.PublicSlot;
import com.tutorhub.dto.PublicTeacher;
import com.tutorhub.security.LoginRequired;
import com.tutorhub.service.PublicService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 家长端接口（需登录——管理员或家长均可，只暴露宣传信息）
 */
@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
@LoginRequired
public class PublicController {

    private final PublicService publicService;

    /** 站点信息：品牌名/简介/联系方式 */
    @GetMapping("/site")
    public R<Map<String, String>> site() {
        return R.ok(publicService.site());
    }

    /** 对外展示的老师列表 */
    @GetMapping("/teachers")
    public R<List<PublicTeacher>> teachers() {
        return R.ok(publicService.teachers());
    }

    /** 对外展示老师的周课表（空闲/占用） */
    @GetMapping("/schedule")
    public R<List<PublicSlot>> schedule() {
        return R.ok(publicService.schedule());
    }
}
