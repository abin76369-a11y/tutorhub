package com.tutorhub.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tutorhub.common.ResultCode;
import com.tutorhub.entity.FeeRecord;
import com.tutorhub.entity.Student;
import com.tutorhub.exception.BusinessException;
import com.tutorhub.mapper.FeeRecordMapper;
import com.tutorhub.mapper.StudentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 收入流水服务
 */
@Service
@RequiredArgsConstructor
public class FeeService {

    private final FeeRecordMapper feeMapper;
    private final StudentMapper studentMapper;

    /** 流水列表：month（2026-11）/ type 过滤，附学生姓名 */
    public List<FeeRecord> list(String month, String type) {
        LambdaQueryWrapper<FeeRecord> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(month)) {
            YearMonth ym = YearMonth.parse(month);
            qw.ge(FeeRecord::getPaidDate, ym.atDay(1))
                    .le(FeeRecord::getPaidDate, ym.atEndOfMonth());
        }
        if (StringUtils.hasText(type)) {
            qw.eq(FeeRecord::getType, type);
        }
        qw.orderByDesc(FeeRecord::getPaidDate).orderByDesc(FeeRecord::getId);
        List<FeeRecord> fees = feeMapper.selectList(qw);
        if (!fees.isEmpty()) {
            List<Long> ids = fees.stream().map(FeeRecord::getStudentId).distinct().toList();
            Map<Long, String> names = studentMapper.selectBatchIds(ids).stream()
                    .collect(Collectors.toMap(Student::getId, Student::getName, (a, b) -> a));
            fees.forEach(f -> f.setStudentName(names.getOrDefault(f.getStudentId(), "")));
        }
        return fees;
    }

    public FeeRecord create(FeeRecord f) {
        if (studentMapper.selectById(f.getStudentId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "学生不存在");
        }
        if (f.getPaidDate() == null) {
            f.setPaidDate(LocalDate.now());
        }
        feeMapper.insert(f);
        return f;
    }

    public void delete(Long id) {
        feeMapper.deleteById(id);
    }
}
