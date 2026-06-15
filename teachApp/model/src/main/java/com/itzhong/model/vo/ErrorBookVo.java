package com.itzhong.model.vo;

import lombok.Data;

import java.util.Date;

@Data
public class ErrorBookVo {

    private Long questionId;

    private String HomeworkName;

    private Integer questionType;

    private Long innerId;

    private String subjectName;

    private Date createdAt;
}
