package com.tutorhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorhub.dto.PublicSlot;
import com.tutorhub.dto.PublicTeacher;
import com.tutorhub.entity.LessonSlot;
import com.tutorhub.entity.Teacher;
import com.tutorhub.mapper.LessonSlotMapper;
import com.tutorhub.mapper.TeacherMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 家长端公开数据服务（只暴露宣传所需信息）
 */
@Service
@RequiredArgsConstructor
public class PublicService {

    private final TeacherMapper teacherMapper;
    private final LessonSlotMapper slotMapper;
    private final SettingService settingService;

    /** 站点信息：品牌名/简介/联系方式 */
    public Map<String, String> site() {
        return settingService.getMap();
    }

    /** 对外展示的老师（仅在职 + show_public=1，不含电话/课时费等内部数据） */
    public List<PublicTeacher> teachers() {
        List<Teacher> list = teacherMapper.selectList(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getStatus, 1)
                .eq(Teacher::getShowPublic, 1)
                .orderByAsc(Teacher::getId));
        return list.stream().map(t -> {
            PublicTeacher p = new PublicTeacher();
            p.setId(t.getId());
            p.setName(t.getName());
            p.setSubjects(t.getSubjects());
            p.setBio(t.getBio());
            p.setTeachYears(t.getTeachYears());
            p.setPhotoUrl(t.getPhotoUrl());
            return p;
        }).collect(Collectors.toList());
    }

    /** 对外展示老师的周课表（仅时间占用，不含学生信息） */
    public List<PublicSlot> schedule() {
        List<PublicTeacher> teachers = teachers();
        if (teachers.isEmpty()) {
            return List.of();
        }
        Map<Long, String> nameMap = teachers.stream()
                .collect(Collectors.toMap(PublicTeacher::getId, PublicTeacher::getName));
        List<LessonSlot> slots = slotMapper.selectList(new LambdaQueryWrapper<LessonSlot>()
                .in(LessonSlot::getTeacherId, nameMap.keySet())
                .orderByAsc(LessonSlot::getWeekday)
                .orderByAsc(LessonSlot::getStartTime));
        return slots.stream().map(s -> {
            PublicSlot p = new PublicSlot();
            p.setTeacherId(s.getTeacherId());
            p.setTeacherName(nameMap.get(s.getTeacherId()));
            p.setWeekday(s.getWeekday());
            p.setStartTime(s.getStartTime());
            p.setDurationMinutes(s.getDurationMinutes());
            return p;
        }).collect(Collectors.toList());
    }
}
