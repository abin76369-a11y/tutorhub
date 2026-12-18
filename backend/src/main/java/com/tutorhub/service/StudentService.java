package com.tutorhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tutorhub.common.PageResult;
import com.tutorhub.common.ResultCode;
import com.tutorhub.entity.Student;
import com.tutorhub.exception.BusinessException;
import com.tutorhub.mapper.StudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 学生服务
 */
@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentMapper studentMapper;

    /** 分页 + 关键字（姓名/家长电话）+ 状态过滤 */
    public PageResult<Student> page(int page, int size, String keyword, String status) {
        LambdaQueryWrapper<Student> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(Student::getName, keyword)
                    .or().like(Student::getParentPhone, keyword)
                    .or().like(Student::getParentName, keyword));
        }
        if (StringUtils.hasText(status)) {
            qw.eq(Student::getStatus, status);
        }
        qw.orderByAsc(Student::getStatus).orderByDesc(Student::getId);
        Page<Student> p = studentMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(p.getTotal(), p.getRecords());
    }

    public List<Student> listAll() {
        return studentMapper.selectList(new LambdaQueryWrapper<Student>()
                .orderByAsc(Student::getStatus).orderByDesc(Student::getId));
    }

    public Student create(Student s) {
        if (!StringUtils.hasText(s.getBillingType())) {
            s.setBillingType("PLATFORM");
        }
        if (!StringUtils.hasText(s.getStatus())) {
            s.setStatus("ACTIVE");
        }
        studentMapper.insert(s);
        return s;
    }

    public Student update(Long id, Student s) {
        if (studentMapper.selectById(id) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "学生不存在");
        }
        s.setId(id);
        studentMapper.updateById(s);
        return studentMapper.selectById(id);
    }

    public void delete(Long id) {
        studentMapper.deleteById(id);
    }

    /** id -> 姓名 映射，供列表展示拼接 */
    public Map<Long, String> nameMap(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        return studentMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Student::getId, Student::getName, (a, b) -> a));
    }

    public Map<Long, String> allNameMap() {
        return studentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Student::getId, Student::getName, (a, b) -> a));
    }
}
