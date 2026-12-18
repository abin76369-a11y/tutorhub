package com.tutorhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 每周固定排课
 */
@Data
@TableName("lesson_slot")
public class LessonSlot {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private Long teacherId;

    private String subject;

    /** 星期几：1周一 ~ 7周日 */
    private Integer weekday;

    private LocalTime startTime;

    /** 时长（分钟） */
    private Integer durationMinutes;

    private LocalDateTime createdAt;

    /** 学生姓名（展示用，不入库） */
    @TableField(exist = false)
    private String studentName;

    /** 老师姓名（展示用，不入库） */
    @TableField(exist = false)
    private String teacherName;

    /** 学生地址（展示用，不入库） */
    @TableField(exist = false)
    private String studentAddress;

    /** 收费模式（展示用，不入库） */
    @TableField(exist = false)
    private String billingType;
}
