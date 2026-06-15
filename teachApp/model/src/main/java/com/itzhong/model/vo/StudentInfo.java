package com.itzhong.model.vo;

import lombok.Data;

@Data
public class StudentInfo extends UserInfoVo{

    /**
     * 学生的班级（适用于学生）
     */
    private String studentClass;

    /**
     * 年级的数字标识符，表示用户的年级
     */
    private String gradeName;

}
