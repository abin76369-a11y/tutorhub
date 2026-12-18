package com.tutorhub.controller;

import com.tutorhub.common.R;
import com.tutorhub.dto.DashboardVO;
import com.tutorhub.security.AdminRequired;
import com.tutorhub.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作台统计
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@AdminRequired
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public R<DashboardVO> stats() {
        return R.ok(dashboardService.stats());
    }
}
