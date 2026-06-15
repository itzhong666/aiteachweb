package com.itzhong.model.dto;

import lombok.Data;

@Data
public class StudentDto extends UserInfoDto{
    /**
     * 年级的数字标识符，表示用户的年级
     */
    private Integer gradeId;

    /**
     * 学生的班级（适用于学生）
     */
    private String studentClass;
}
