package com.tutorhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 老师月度结算单
 */
@Data
@TableName("settlement")
public class Settlement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long teacherId;

    /** 结算月份，如 2026-11 */
    private String month;

    /** 总课时（小时） */
    private BigDecimal totalHours;

    /** 应付金额（元） */
    private BigDecimal amount;

    /** PENDING未结 / SETTLED已结 */
    private String status;

    private LocalDate settledDate;

    private LocalDateTime createdAt;

    /** 老师姓名（展示用，不入库） */
    @TableField(exist = false)
    private String teacherName;
}
