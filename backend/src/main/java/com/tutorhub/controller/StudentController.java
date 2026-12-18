package com.tutorhub.controller;

import com.tutorhub.common.PageResult;
import com.tutorhub.common.R;
import com.tutorhub.entity.Student;
import com.tutorhub.security.AdminRequired;
import com.tutorhub.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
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
 * 学生管理
 */
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@AdminRequired
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public R<PageResult<Student>> page(@RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String status) {
        return R.ok(studentService.page(page, size, keyword, status));
    }

    /** 全部学生（下拉选择用） */
    @GetMapping("/all")
    public R<List<Student>> all() {
        return R.ok(studentService.listAll());
    }

    @PostMapping
    public R<Student> create(@RequestBody Student s) {
        return R.ok(studentService.create(s));
    }

    @PutMapping("/{id}")
    public R<Student> update(@PathVariable Long id, @RequestBody Student s) {
        return R.ok(studentService.update(id, s));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return R.ok();
    }
}
