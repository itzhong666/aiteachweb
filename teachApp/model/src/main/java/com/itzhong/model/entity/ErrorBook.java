package com.itzhong.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("error_book")
public class ErrorBook extends BaseEntity{

    private Long userId;

    private Long questionId;
}
