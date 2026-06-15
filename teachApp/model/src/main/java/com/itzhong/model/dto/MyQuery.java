package com.itzhong.model.dto;

import lombok.Data;

@Data
public class MyQuery {

    private String realName;

    private Long majorId;

    private Long subjectId;

    private Integer current;

    private Integer size;
}
