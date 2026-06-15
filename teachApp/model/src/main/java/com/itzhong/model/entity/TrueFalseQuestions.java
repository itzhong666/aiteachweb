package com.itzhong.model.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author itzhong
 * @since 2025-06-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("true_false_questions")
public class TrueFalseQuestions {

    private Long questionId;

    private Byte correctAnswer;

    @Schema(description = "逻辑删除")
    @TableLogic
    @TableField("delete_id")
    @JsonIgnore
    private Byte deleteId;
}
