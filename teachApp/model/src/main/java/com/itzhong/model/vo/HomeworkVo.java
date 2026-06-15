package com.itzhong.model.vo;

import lombok.Data;

@Data
public class HomeworkVo {

    private Long id;

    private String name;

    private String subjectName;

    private Integer time;

    private Double score;

    //对于学生：0已完成 1未完成
    //对于老师：0未发布 1已发布
    private Integer status;
}
