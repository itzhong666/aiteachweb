package com.itzhong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import java.io.Serializable;
import java.util.List;

/**
 * 填空题实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("fill_in_blank_questions")
public class FillInBlankQuestions implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键")
    @TableId(value = "question_id", type = IdType.INPUT)
    private Long questionId;

    private Integer blankCount;

    /**
     * 每个空的答案数组，例如 ["氧气", "叶绿体"]
     */
    @TableField(value = "answers", typeHandler = JacksonTypeHandler.class)
    private String answers;

    @Schema(description = "逻辑删除")
    @TableLogic
    @TableField("delete_id")
    @JsonIgnore
    private Byte deleteId;

}