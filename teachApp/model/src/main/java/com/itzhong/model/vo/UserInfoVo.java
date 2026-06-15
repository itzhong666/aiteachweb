package com.itzhong.model.vo;

import com.baomidou.mybatisplus.annotation.TableName;
import com.itzhong.model.entity.BaseEntity;
import com.itzhong.model.enums.BaseStatus;
import com.itzhong.model.enums.GenderEnum;
import com.itzhong.model.enums.RoleEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@TableName("userInfo")
@Accessors(chain = true)
@Schema(description = "用户基本信息表")
public class UserInfoVo extends BaseEntity {

    /**
     * 学工号，唯一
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
     * 用户角色: 0-管理员(admin), 1-教师(teacher), 2-学生(student)
     */
    private RoleEnum roleId;

    /**
     * 用户的电子邮箱地址，必须唯一
     */
    private String email;

    /**
     * 用户的手机号码，必须唯一
     */
    private String phone;

    /**
     * 性别: 0-男(male), 1-女(female), 2-未知(unknown)
     */
    private GenderEnum genderId;

    /**
     * 用户最后一次登录时间
     */
    private LocalDateTime lastLogin;

    /**
     * 账户状态: 0-活跃(active), 1-不活跃(inactive), 2-封禁(banned)
     */
    private BaseStatus statusId;

    /**
     * 用户头像链接
     */
    private String avatarUrl;

    /**
     * 用户所属院系或部门（适用于教师或学生）
     */
    private String departmentName;

    /**
     * 用户的专业（适用于学生）
     */
    private String majorName;

    /**
     * 学校的数字标识符，表示用户所属学校
     */
    private String schoolName;


    private Long departmentId;


    private Integer schoolType;



}
