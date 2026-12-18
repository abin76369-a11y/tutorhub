package com.tutorhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 老师
 */
@Data
@TableName("teacher")
public class Teacher {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String phone;

    /** 教授科目，逗号分隔 */
    private String subjects;

    /** 老师课时费（元/小时） */
    private BigDecimal hourlyRate;

    /** 抽成比例（%），学费经手模式使用 */
    private BigDecimal commissionRate;

    /** 简历介绍（家长端展示） */
    private String bio;

    /** 教龄（年） */
    private Integer teachYears;

    /** 照片URL */
    private String photoUrl;

    /** 是否在家长端展示：1是 0否 */
    private Integer showPublic;

    /** 1在职 0离职 */
    private Integer status;

    private String notes;

    private LocalDateTime createdAt;
}
