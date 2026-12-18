package com.tutorhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorhub.dto.DashboardVO;
import com.tutorhub.entity.FeeRecord;
import com.tutorhub.entity.LessonRecord;
import com.tutorhub.entity.Settlement;
import com.tutorhub.entity.Student;
import com.tutorhub.entity.Teacher;
import com.tutorhub.mapper.FeeRecordMapper;
import com.tutorhub.mapper.LessonRecordMapper;
import com.tutorhub.mapper.SettlementMapper;
import com.tutorhub.mapper.StudentMapper;
import com.tutorhub.mapper.TeacherMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 工作台统计
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final LessonRecordMapper recordMapper;
    private final FeeRecordMapper feeMapper;
    private final SettlementMapper settlementMapper;

    public DashboardVO stats() {
        YearMonth ym = YearMonth.now();
        DashboardVO vo = new DashboardVO();

        vo.setActiveStudents(studentMapper.selectCount(
                new LambdaQueryWrapper<Student>().eq(Student::getStatus, "ACTIVE")));
        vo.setActiveTeachers(teacherMapper.selectCount(
                new LambdaQueryWrapper<Teacher>().eq(Teacher::getStatus, 1)));

        // 本月课时
        List<LessonRecord> monthRecords = recordMapper.selectList(new LambdaQueryWrapper<LessonRecord>()
                .in(LessonRecord::getStatus, "DONE", "MAKEUP")
                .ge(LessonRecord::getLessonDate, ym.atDay(1))
                .le(LessonRecord::getLessonDate, ym.atEndOfMonth()));
        vo.setMonthHours(monthRecords.stream()
                .map(r -> r.getHours() == null ? BigDecimal.ZERO : r.getHours())
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // 本月收入
        List<FeeRecord> monthFees = feeMapper.selectList(new LambdaQueryWrapper<FeeRecord>()
                .ge(FeeRecord::getPaidDate, ym.atDay(1))
                .le(FeeRecord::getPaidDate, ym.atEndOfMonth()));
        vo.setMonthIncome(monthFees.stream()
                .map(f -> f.getAmount() == null ? BigDecimal.ZERO : f.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // 本月应结（老师结算单）
        List<Settlement> monthSettlements = settlementMapper.selectList(
                new LambdaQueryWrapper<Settlement>().eq(Settlement::getMonth, ym.toString()));
        vo.setMonthOutcome(monthSettlements.stream()
                .map(s -> s.getAmount() == null ? BigDecimal.ZERO : s.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        vo.setMonthProfit(vo.getMonthIncome().subtract(vo.getMonthOutcome()));

        // 最近 8 条课时（附姓名）
        List<LessonRecord> recent = recordMapper.selectList(new LambdaQueryWrapper<LessonRecord>()
                .orderByDesc(LessonRecord::getLessonDate)
                .orderByDesc(LessonRecord::getId)
                .last("LIMIT 8"));
        if (!recent.isEmpty()) {
            List<Long> studentIds = recent.stream().map(LessonRecord::getStudentId).distinct().toList();
            List<Long> teacherIds = recent.stream().map(LessonRecord::getTeacherId).distinct().toList();
            Map<Long, String> studentNames = studentMapper.selectBatchIds(studentIds).stream()
                    .collect(Collectors.toMap(Student::getId, Student::getName, (a, b) -> a));
            Map<Long, String> teacherNames = teacherMapper.selectBatchIds(teacherIds).stream()
                    .collect(Collectors.toMap(Teacher::getId, Teacher::getName, (a, b) -> a));
            recent.forEach(r -> {
                r.setStudentName(studentNames.getOrDefault(r.getStudentId(), ""));
                r.setTeacherName(teacherNames.getOrDefault(r.getTeacherId(), ""));
            });
        }
        vo.setRecentRecords(recent);
        return vo;
    }
}
