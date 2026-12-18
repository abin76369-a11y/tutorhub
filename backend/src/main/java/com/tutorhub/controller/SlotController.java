package com.tutorhub.controller;

import com.tutorhub.common.R;
import com.tutorhub.entity.LessonSlot;
import com.tutorhub.security.AdminRequired;
import com.tutorhub.service.SlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 排课管理
 */
@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
@AdminRequired
public class SlotController {

    private final SlotService slotService;

    @GetMapping
    public R<List<LessonSlot>> list() {
        return R.ok(slotService.listAll());
    }

    @PostMapping
    public R<LessonSlot> create(@RequestBody LessonSlot slot) {
        return R.ok(slotService.create(slot));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        slotService.delete(id);
        return R.ok();
    }
}
