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
 * 收入流水（学费/介绍费）
 */
@Data
@TableName("fee_record")
public class FeeRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    /** TUITION学费 / COMMISSION介绍费 */
    private String type;

    private BigDecimal amount;

    private LocalDate paidDate;

    /** 对应周期说明，如 2026年11月 */
    private String periodDesc;

    private String notes;

    private LocalDateTime createdAt;

    /** 学生姓名（展示用，不入库） */
    @TableField(exist = false)
    private String studentName;
}
