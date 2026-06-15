package com.itzhong.server.AIEntity;

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * <p>
 * 作业评测记录表
 * </p>
 *
 * @author itzhong
 * @since 2025-06-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("homework_evaluations")
@AllArgsConstructor
@NoArgsConstructor
public class HomeworkEvaluationsAI {

    @ToolParam(required = false, description = "用户ID")
    private Long userId;

    /**
     * 作业ID
     */
    @ToolParam(required = false, description = "作业ID")
    private Long homeworkId;

    /**
     * 评分
     */
    @ToolParam(required = false, description = "作业的总分")
    private BigDecimal score;

    /**
     * 评语内容
     */
    @ToolParam(required = false, description = "评语内容")
    private String comment;

}
