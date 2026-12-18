package com.tutorhub.dto;

import lombok.Data;

import java.time.LocalTime;

/**
 * 家长端课表条目（仅老师+时间，不含学生信息）
 */
@Data
public class PublicSlot {

    private Long teacherId;

    private String teacherName;

    /** 星期几：1周一 ~ 7周日 */
    private Integer weekday;

    private LocalTime startTime;

    private Integer durationMinutes;
}
