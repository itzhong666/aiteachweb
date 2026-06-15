package com.itzhong.model.vo;

import lombok.Data;

import java.util.Date;

@Data
public class PptInfoVo {

    private Long id;

    private String name;

    private String courseName;

    private String pptUrl;

    private String subjectName;

    private Date createdAt;
}
