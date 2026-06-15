package com.itzhong.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RoleEnum implements BaseEnum{

    ADMIN(0, "管理员"),
    TEACHER(1, "教师"),
    STUDENT(2, "学生");

    @EnumValue
    @JsonValue
    private Integer code;

    private String name;

    RoleEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getName() {
        return this.name;
    }
}
