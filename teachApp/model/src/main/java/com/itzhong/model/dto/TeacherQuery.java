package com.itzhong.model.dto;

import lombok.Data;

@Data
public class TeacherQuery {

    private String realName;

    private String workId;

    private Long subjectId;

    private Integer current;

    private Integer pageSize;
}
