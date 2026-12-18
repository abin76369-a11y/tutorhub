package com.tutorhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorhub.common.ResultCode;
import com.tutorhub.entity.LessonRecord;
import com.tutorhub.entity.Settlement;
import com.tutorhub.entity.Teacher;
import com.tutorhub.exception.BusinessException;
import com.tutorhub.mapper.LessonRecordMapper;
import com.tutorhub.mapper.SettlementMapper;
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
 * 老师结算服务：按月汇总课时，生成/结清结算单
 */
@Service
@RequiredArgsConstructor
public class SettlementService {

    private final SettlementMapper settlementMapper;
    private final LessonRecordMapper recordMapper;
    private final TeacherMapper teacherMapper;

    /** 结算单列表：month 过滤，附老师姓名 */
    public List<Settlement> list(String month) {
        LambdaQueryWrapper<Settlement> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(month)) {
            qw.eq(Settlement::getMonth, month);
        }
        qw.orderByDesc(Settlement::getMonth).orderByDesc(Settlement::getId);
        List<Settlement> list = settlementMapper.selectList(qw);
        if (!list.isEmpty()) {
            List<Long> ids = list.stream().map(Settlement::getTeacherId).distinct().toList();
            Map<Long, String> names = teacherMapper.selectBatchIds(ids).stream()
                    .collect(Collectors.toMap(Teacher::getId, Teacher::getName, (a, b) -> a));
            list.forEach(s -> s.setTeacherName(names.getOrDefault(s.getTeacherId(), "")));
        }
        return list;
    }

    /**
     * 生成某老师某月结算单：汇总该月正常+补课课时的应付金额。
     * 已结清的单不重算；已存在未结的单刷新金额。
     */
    public Settlement generate(Long teacherId, String month) {
        if (teacherMapper.selectById(teacherId) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "老师不存在");
        }
        YearMonth ym = YearMonth.parse(month);
        Settlement existing = settlementMapper.selectOne(new LambdaQueryWrapper<Settlement>()
                .eq(Settlement::getTeacherId, teacherId)
                .eq(Settlement::getMonth, month));
        if (existing != null && "SETTLED".equals(existing.getStatus())) {
            return existing;
        }

        List<LessonRecord> records = recordMapper.selectList(new LambdaQueryWrapper<LessonRecord>()
                .eq(LessonRecord::getTeacherId, teacherId)
                .in(LessonRecord::getStatus, "DONE", "MAKEUP")
                .ge(LessonRecord::getLessonDate, ym.atDay(1))
                .le(LessonRecord::getLessonDate, ym.atEndOfMonth()));
        BigDecimal hours = records.stream()
                .map(r -> r.getHours() == null ? BigDecimal.ZERO : r.getHours())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal amount = records.stream()
                .map(r -> r.getTeacherFee() == null ? BigDecimal.ZERO : r.getTeacherFee())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (existing != null) {
            existing.setTotalHours(hours);
            existing.setAmount(amount);
            settlementMapper.updateById(existing);
            return existing;
        }
        Settlement s = new Settlement();
        s.setTeacherId(teacherId);
        s.setMonth(month);
        s.setTotalHours(hours);
        s.setAmount(amount);
        s.setStatus("PENDING");
        settlementMapper.insert(s);
        return s;
    }

    public Settlement settle(Long id) {
        Settlement s = settlementMapper.selectById(id);
        if (s == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "结算单不存在");
        }
        s.setStatus("SETTLED");
        s.setSettledDate(LocalDate.now());
        settlementMapper.updateById(s);
        return s;
    }
}
