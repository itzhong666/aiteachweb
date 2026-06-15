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

import java.util.List;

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
@TableName("fill_in_blank_questions")
@AllArgsConstructor
@NoArgsConstructor
public class FillInBlankQuestionsAI extends QuestionsAI{

    @ToolParam(required = false, description = "空的数量")
    private Integer blankCount;

    /**
     * 每个空的答案数组，例如 (氧气,叶绿体)
     */
    @ToolParam(required = false, description = "每个空的答案,以String类型存储,例如(氧气,叶绿体)")
    private String answers;

}
