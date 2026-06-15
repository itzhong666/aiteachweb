package com.itzhong.server.AIEntity;



import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName("true_false_questions")
@AllArgsConstructor
@NoArgsConstructor
public class TrueFalseQuestionsAI extends QuestionsAI{

    @ToolParam(required = false, description = "正确答案")
    private Boolean correctAnswer;


}
