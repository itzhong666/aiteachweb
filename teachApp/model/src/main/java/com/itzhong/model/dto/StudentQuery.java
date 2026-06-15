package com.itzhong.model.dto;

import lombok.Data;

@Data
public class StudentQuery {

    private String realName;

    private String workId;

    private Long departmentId;

    private Long majorId;

    private Integer current;

    private Integer pageSize;
}
