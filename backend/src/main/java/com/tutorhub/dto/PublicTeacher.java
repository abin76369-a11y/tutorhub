package com.tutorhub.dto;

import lombok.Data;

/**
 * 家长端展示的老师信息（不含电话、课时费等内部数据）
 */
@Data
public class PublicTeacher {

    private Long id;

    private String name;

    /** 科目，逗号分隔 */
    private String subjects;

    /** 简历介绍 */
    private String bio;

    /** 教龄（年） */
    private Integer teachYears;

    /** 照片URL */
    private String photoUrl;
}
