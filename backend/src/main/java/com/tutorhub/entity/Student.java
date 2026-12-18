package com.tutorhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 学生
 */
@Data
@TableName("student")
public class Student {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String grade;

    private String school;

    /** 所需科目，逗号分隔 */
    private String subjects;

    /** 上门地址 */
    private String address;

    private String parentName;

    private String parentPhone;

    /** 收费模式：PLATFORM学费经手 / DIRECT家长直付老师 */
    private String billingType;

    /** 学费标准（元/小时），DIRECT 模式可为 0 */
    private BigDecimal feePerHour;

    /** ACTIVE在读 / PAUSED停课 / FINISHED结课 */
    private String status;

    private String notes;

    private LocalDateTime createdAt;
}
