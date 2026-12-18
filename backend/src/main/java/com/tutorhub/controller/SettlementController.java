package com.tutorhub.controller;

import com.tutorhub.common.R;
import com.tutorhub.entity.Settlement;
import com.tutorhub.security.AdminRequired;
import com.tutorhub.service.SettlementService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 老师结算
 */
@RestController
@RequestMapping("/api/settlements")
@RequiredArgsConstructor
@AdminRequired
public class SettlementController {

    private final SettlementService settlementService;

    /** 生成结算单请求 */
    @Data
    public static class GenerateRequest {
        private Long teacherId;
        private String month;
    }

    @GetMapping
    public R<List<Settlement>> list(@RequestParam(required = false) String month) {
        return R.ok(settlementService.list(month));
    }

    /** 按老师+月份汇总生成结算单 */
    @PostMapping("/generate")
    public R<Settlement> generate(@RequestBody GenerateRequest req) {
        return R.ok(settlementService.generate(req.getTeacherId(), req.getMonth()));
    }

    /** 标记已结清 */
    @PutMapping("/{id}/settle")
    public R<Settlement> settle(@PathVariable Long id) {
        return R.ok(settlementService.settle(id));
    }
}
