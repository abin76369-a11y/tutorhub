package com.tutorhub.dto;

import com.tutorhub.entity.LessonRecord;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 工作台统计
 */
@Data
public class DashboardVO {

    /** 本年在读学生数 */
    private Long activeStudents;

    /** 在职老师数 */
    private Long activeTeachers;

    /** 本月课时（小时） */
    private BigDecimal monthHours;

    /** 本月收入 */
    private BigDecimal monthIncome;

    /** 本月支出（老师结算） */
    private BigDecimal monthOutcome;

    /** 本月利润 = 收入 - 支出 */
    private BigDecimal monthProfit;

    /** 最近 8 条课时记录（含学生/老师姓名） */
    private List<LessonRecord> recentRecords;
}
