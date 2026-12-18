package com.tutorhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorhub.common.ResultCode;
import com.tutorhub.entity.LessonSlot;
import com.tutorhub.entity.Student;
import com.tutorhub.entity.Teacher;
import com.tutorhub.exception.BusinessException;
import com.tutorhub.mapper.LessonSlotMapper;
import com.tutorhub.mapper.StudentMapper;
import com.tutorhub.mapper.TeacherMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 排课服务
 */
@Service
@RequiredArgsConstructor
public class SlotService {

    private final LessonSlotMapper slotMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;

    /** 全部排课，附学生/老师姓名与地址（前端周视图直接使用） */
    public List<LessonSlot> listAll() {
        List<LessonSlot> slots = slotMapper.selectList(
                new LambdaQueryWrapper<LessonSlot>().orderByAsc(LessonSlot::getWeekday)
                        .orderByAsc(LessonSlot::getStartTime));
        Map<Long, Student> students = studentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Student::getId, s -> s, (a, b) -> a));
        Map<Long, Teacher> teachers = teacherMapper.selectList(null).stream()
                .collect(Collectors.toMap(Teacher::getId, t -> t, (a, b) -> a));
        for (LessonSlot slot : slots) {
            Student s = students.get(slot.getStudentId());
            Teacher t = teachers.get(slot.getTeacherId());
            if (s != null) {
                slot.setStudentName(s.getName());
                slot.setStudentAddress(s.getAddress());
                slot.setBillingType(s.getBillingType());
            }
            if (t != null) {
                slot.setTeacherName(t.getName());
            }
        }
        return slots;
    }

    public LessonSlot create(LessonSlot slot) {
        if (studentMapper.selectById(slot.getStudentId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "学生不存在");
        }
        if (teacherMapper.selectById(slot.getTeacherId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "老师不存在");
        }
        if (slot.getDurationMinutes() == null) {
            slot.setDurationMinutes(120);
        }
        slotMapper.insert(slot);
        return slot;
    }

    public void delete(Long id) {
        slotMapper.deleteById(id);
    }
}
