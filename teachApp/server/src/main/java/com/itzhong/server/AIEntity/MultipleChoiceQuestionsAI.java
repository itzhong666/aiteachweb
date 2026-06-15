package com.itzhong.server.AIEntity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.ai.tool.annotation.ToolParam;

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
@TableName("multiple_choice_questions")
@AllArgsConstructor
@NoArgsConstructor
public class MultipleChoiceQuestionsAI extends QuestionsAI{

    @ToolParam(required = false, description = "A选项的内容")
    private String optionA;

    @ToolParam(required = false, description = "B选项的内容")
    private String optionB;

    @ToolParam(required = false, description = "C选项的内容")
    private String optionC;

    @ToolParam(required = false, description = "D选项的内容")
    private String optionD;

    @ToolParam(required = false, description = "正确的答案")
    private String correctAnswer;



}
