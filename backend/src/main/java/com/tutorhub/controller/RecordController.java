package com.tutorhub.controller;

import com.tutorhub.common.R;
import com.tutorhub.entity.LessonRecord;
import com.tutorhub.security.AdminRequired;
import com.tutorhub.service.RecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * 课时记录
 */
@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
@AdminRequired
public class RecordController {

    private final RecordService recordService;

    @GetMapping
    public R<List<LessonRecord>> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String month,
            @RequestParam(required = false) Long studentId) {
        return R.ok(recordService.list(date, month, studentId));
    }

    @PostMapping
    public R<LessonRecord> create(@RequestBody LessonRecord r) {
        return R.ok(recordService.create(r));
    }

    @PutMapping("/{id}")
    public R<LessonRecord> update(@PathVariable Long id, @RequestBody LessonRecord r) {
        return R.ok(recordService.update(id, r));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        recordService.delete(id);
        return R.ok();
    }
}
