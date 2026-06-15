package com.itzhong.model.vo;

import lombok.Data;

@Data
public class HomeworkDetailVo {

    /**
     * 作业名称
     */
    private String name;

    /**
     * 作业描述（可为空）
     */
    private String description;

    /**
     * 发布人ID（对应用户表user.id）
     */
    private String publisherName;

    /**
     * 关联文档ID（如附件、PDF等资源，可为空）
     */
    private String documentName;

    /**
     * 学科ID（对应学科表subject.id）
     */
    private String subjectName;



    private Double score;

    /**
     * 做题时长要求
     */
    private Integer time;


    private Integer status;

}
