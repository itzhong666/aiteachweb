package com.itzhong.model.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;



public enum GenderEnum implements BaseEnum{
    MALE(0, "男"),
    FEMALE(1, "女"),
    UNKNOWN(2, "未知");

    @EnumValue
    @JsonValue
    private Integer code;

    private String name;

    GenderEnum(Integer code, String name) {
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
