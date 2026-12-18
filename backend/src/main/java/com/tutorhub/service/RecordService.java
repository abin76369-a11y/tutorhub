package com.tutorhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorhub.common.ResultCode;
import com.tutorhub.entity.LessonRecord;
import com.tutorhub.entity.Student;
import com.tutorhub.entity.Teacher;
import com.tutorhub.exception.BusinessException;
import com.tutorhub.mapper.LessonRecordMapper;
import com.tutorhub.mapper.StudentMapper;
import com.tutorhub.mapper.TeacherMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 课时记录服务（核心业务：按收费模式自动计算金额）
 */
@Service
@RequiredArgsConstructor
public class RecordService {

    private final LessonRecordMapper recordMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;

    /**
     * 查询课时：date 按天 / month 按 2026-11 / studentId 过滤，附姓名
     */
    public List<LessonRecord> list(LocalDate date, String month, Long studentId) {
        LambdaQueryWrapper<LessonRecord> qw = new LambdaQueryWrapper<>();
        if (date != null) {
            qw.eq(LessonRecord::getLessonDate, date);
        }
        if (StringUtils.hasText(month)) {
            YearMonth ym = YearMonth.parse(month);
            qw.ge(LessonRecord::getLessonDate, ym.atDay(1))
                    .le(LessonRecord::getLessonDate, ym.atEndOfMonth());
        }
        if (studentId != null) {
            qw.eq(LessonRecord::getStudentId, studentId);
        }
        qw.orderByDesc(LessonRecord::getLessonDate).orderByDesc(LessonRecord::getId);
        List<LessonRecord> records = recordMapper.selectList(qw);
        fillNames(records);
        return records;
    }

    /**
     * 记课时：按学生收费模式自动计算应收/应付
     * PLATFORM：应收 = 学费标准 × 课时，应付 = 老师时薪 × 课时
     * DIRECT：家长直付老师，应收应付均记 0（收入走介绍费流水）
     */
    public LessonRecord create(LessonRecord r) {
        Student s = studentMapper.selectById(r.getStudentId());
        if (s == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "学生不存在");
        }
        Teacher t = teacherMapper.selectById(r.getTeacherId());
        if (t == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "老师不存在");
        }
        if (r.getHours() == null) {
            r.setHours(new BigDecimal("2"));
        }
        if (!StringUtils.hasText(r.getStatus())) {
            r.setStatus("DONE");
        }
        applyFees(r, s, t);
        recordMapper.insert(r);
        fillNames(List.of(r));
        return r;
    }

    /** 修改课时（状态/课时/日期等），金额按最新快照重算 */
    public LessonRecord update(Long id, LessonRecord r) {
        LessonRecord old = recordMapper.selectById(id);
        if (old == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "课时记录不存在");
        }
        Student s = studentMapper.selectById(r.getStudentId() != null ? r.getStudentId() : old.getStudentId());
        Teacher t = teacherMapper.selectById(r.getTeacherId() != null ? r.getTeacherId() : old.getTeacherId());
        if (s == null || t == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "学生或老师不存在");
        }
        r.setId(id);
        applyFees(r, s, t);
        recordMapper.updateById(r);
        LessonRecord updated = recordMapper.selectById(id);
        fillNames(List.of(updated));
        return updated;
    }

    public void delete(Long id) {
        recordMapper.deleteById(id);
    }

    /** 请假不产生费用，正常/补课按收费模式计费 */
    private void applyFees(LessonRecord r, Student s, Teacher t) {
        if ("LEAVE".equals(r.getStatus())) {
            r.setStudentFee(BigDecimal.ZERO);
            r.setTeacherFee(BigDecimal.ZERO);
            return;
        }
        if ("PLATFORM".equals(s.getBillingType())) {
            BigDecimal hours = r.getHours() == null ? BigDecimal.ZERO : r.getHours();
            r.setStudentFee(hours.multiply(s.getFeePerHour() == null ? BigDecimal.ZERO : s.getFeePerHour()));
            r.setTeacherFee(hours.multiply(t.getHourlyRate() == null ? BigDecimal.ZERO : t.getHourlyRate()));
        } else {
            r.setStudentFee(BigDecimal.ZERO);
            r.setTeacherFee(BigDecimal.ZERO);
        }
    }

    private void fillNames(List<LessonRecord> records) {
        if (records.isEmpty()) {
            return;
        }
        List<Long> studentIds = records.stream().map(LessonRecord::getStudentId).distinct().toList();
        List<Long> teacherIds = records.stream().map(LessonRecord::getTeacherId).distinct().toList();
        Map<Long, String> studentNames = studentMapper.selectBatchIds(studentIds).stream()
                .collect(Collectors.toMap(Student::getId, Student::getName, (a, b) -> a));
        Map<Long, String> teacherNames = teacherMapper.selectBatchIds(teacherIds).stream()
                .collect(Collectors.toMap(Teacher::getId, Teacher::getName, (a, b) -> a));
        records.forEach(r -> {
            r.setStudentName(studentNames.getOrDefault(r.getStudentId(), ""));
            r.setTeacherName(teacherNames.getOrDefault(r.getTeacherId(), ""));
        });
    }
}
