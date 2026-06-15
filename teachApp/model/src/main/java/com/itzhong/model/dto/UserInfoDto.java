package com.itzhong.model.dto;

import com.itzhong.model.enums.GenderEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserInfoDto {
    /**
     * 学工号
     */
    private String workId;

    /**
     * 登录用户名
     */
    private String username;

    /**
     * 用户的真实姓名
     */
    private String realName;

    /**
     * 用户的电子邮箱地址，必须唯一
     */
    private String email;

    /**
     * 性别: 0-男(male), 1-女(female), 2-未知(unknown)
     */
    private GenderEnum genderId;

    /**
     * 用户最后一次登录时间
     */
    private LocalDateTime lastLogin;


    /**
     * 用户头像链接
     */
    private String avatarUrl;

    /**
     * 用户所属院系或部门（适用于教师或学生）
     */
    private Integer departmentId;

    /**
     * 用户的专业（适用于学生）
     */
    private Integer majorId;

    /**
     * 学校的数字标识符，表示用户所属学校
     */
    private Integer schoolId;



}
