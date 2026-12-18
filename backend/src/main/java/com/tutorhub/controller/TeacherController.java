package com.tutorhub.controller;

import com.tutorhub.common.R;
import com.tutorhub.entity.Teacher;
import com.tutorhub.security.AdminRequired;
import com.tutorhub.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 老师管理
 */
@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
@AdminRequired
public class TeacherController {

    private final TeacherService teacherService;

    @GetMapping
    public R<List<Teacher>> list() {
        return R.ok(teacherService.list());
    }

    @PostMapping
    public R<Teacher> create(@RequestBody Teacher t) {
        return R.ok(teacherService.create(t));
    }

    @PutMapping("/{id}")
    public R<Teacher> update(@PathVariable Long id, @RequestBody Teacher t) {
        return R.ok(teacherService.update(id, t));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        teacherService.delete(id);
        return R.ok();
    }
}
