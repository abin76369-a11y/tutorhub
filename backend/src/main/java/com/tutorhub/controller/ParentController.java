package com.tutorhub.controller;

import com.tutorhub.common.PageResult;
import com.tutorhub.common.R;
import com.tutorhub.entity.ParentUser;
import com.tutorhub.security.AdminRequired;
import com.tutorhub.service.ParentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 家长管理（管理员）
 */
@RestController
@RequestMapping("/api/parents")
@RequiredArgsConstructor
@AdminRequired
public class ParentController {

    private final ParentService parentService;

    @GetMapping
    public R<PageResult<ParentUser>> page(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestParam(required = false) String keyword) {
        return R.ok(parentService.page(page, size, keyword));
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        parentService.delete(id);
        return R.ok();
    }
}
