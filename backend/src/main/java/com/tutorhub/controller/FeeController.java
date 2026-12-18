package com.tutorhub.controller;

import com.tutorhub.common.R;
import com.tutorhub.entity.FeeRecord;
import com.tutorhub.security.AdminRequired;
import com.tutorhub.service.FeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 收入流水
 */
@RestController
@RequestMapping("/api/fees")
@RequiredArgsConstructor
@AdminRequired
public class FeeController {

    private final FeeService feeService;

    @GetMapping
    public R<List<FeeRecord>> list(@RequestParam(required = false) String month,
                                   @RequestParam(required = false) String type) {
        return R.ok(feeService.list(month, type));
    }

    @PostMapping
    public R<FeeRecord> create(@RequestBody FeeRecord f) {
        return R.ok(feeService.create(f));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        feeService.delete(id);
        return R.ok();
    }
}
