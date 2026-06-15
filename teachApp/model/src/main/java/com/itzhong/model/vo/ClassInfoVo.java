package com.itzhong.model.vo;


import lombok.Data;

@Data
public class ClassInfoVo {

    private Long id;

    /**
     * 课件名称
     */
    private String name;

    /**
     * 课件描述
     */
    private String description;

    /**
     * 专业ID
     */
    private String subjectName;

    private String docUrl;
}
