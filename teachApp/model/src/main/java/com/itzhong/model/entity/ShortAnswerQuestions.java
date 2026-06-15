package com.itzhong.model.entity;

import com.baomidou.mybatisplus.annotation.*;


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
@TableName("short_answer_questions")
public class ShortAnswerQuestions {

    private Long questionId;

    private String sampleAnswer;

    @Schema(description = "逻辑删除")
    @TableLogic
    @TableField("delete_id")
    @JsonIgnore
    private Byte deleteId;


}
