package com.itzhong.server.AIEntity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.itzhong.model.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.ai.tool.annotation.ToolParam;

import java.math.BigDecimal;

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
@TableName("questions")
@AllArgsConstructor
@NoArgsConstructor
public class QuestionsAI{

    /**
     * 题目类型: 1=选择题, 2=判断题, 3=简答题, 4=填空题
     */
    @ToolParam(required = false, description = "题目类型: 1=选择题, 2=判断题, 3=简答题, 4=填空题")
    private Integer questionType;

    /**
     * 题干内容
     */
    @ToolParam(required = false, description = "题干内容")
    private String content;

    /**
     * 题目分值
     */
    @ToolParam(required = false, description = "题目分值")
    private BigDecimal score;

    /**
     * 难度等级（1~5）
     */
    @ToolParam(required = false, description = "难度等级（1~5）数字越大，难度越高")
    private Integer difficulty;


    /**
     * 所属作业ID
     */
    @ToolParam(required = false, description = "所属作业ID")
    private Long homeworkId;

    /**
     * 在当前作业中题号（顺序编号）
     */
    @ToolParam(required = false, description = "在当前作业中题号（顺序编号）")
    private Long innerId;

}
