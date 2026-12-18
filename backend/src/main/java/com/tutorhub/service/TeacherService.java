package com.tutorhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorhub.common.ResultCode;
import com.tutorhub.entity.Teacher;
import com.tutorhub.exception.BusinessException;
import com.tutorhub.mapper.TeacherMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 老师服务
 */
@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherMapper teacherMapper;

    /** 全部老师：在职在前，后按 id 倒序 */
    public List<Teacher> list() {
        return teacherMapper.selectList(new LambdaQueryWrapper<Teacher>()
                .orderByDesc(Teacher::getStatus)
                .orderByDesc(Teacher::getId));
    }

    public Teacher create(Teacher t) {
        teacherMapper.insert(t);
        return t;
    }

    public Teacher update(Long id, Teacher t) {
        Teacher old = teacherMapper.selectById(id);
        if (old == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "老师不存在");
        }
        t.setId(id);
        teacherMapper.updateById(t);
        return teacherMapper.selectById(id);
    }

    public void delete(Long id) {
        teacherMapper.deleteById(id);
    }

    /** id -> 姓名 映射，供列表展示拼接 */
    public Map<Long, String> nameMap(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        return teacherMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Teacher::getId, Teacher::getName, (a, b) -> a));
    }

    public Map<Long, String> allNameMap() {
        return teacherMapper.selectList(null).stream()
                .collect(Collectors.toMap(Teacher::getId, Teacher::getName, (a, b) -> a));
    }
}
