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
 * 课时记录
 */
@Data
@TableName("lesson_record")
public class LessonRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long studentId;

    private Long teacherId;

    private String subject;

    private LocalDate lessonDate;

    /** 课时（小时） */
    private BigDecimal hours;

    /** DONE正常 / LEAVE请假 / MAKEUP补课 */
    private String status;

    /** 应收学费快照（PLATFORM 模式才有值） */
    private BigDecimal studentFee;

    /** 应付老师快照（PLATFORM 模式才有值） */
    private BigDecimal teacherFee;

    private String notes;

    private LocalDateTime createdAt;

    /** 学生姓名（展示用，不入库） */
    @TableField(exist = false)
    private String studentName;

    /** 老师姓名（展示用，不入库） */
    @TableField(exist = false)
    private String teacherName;
}
