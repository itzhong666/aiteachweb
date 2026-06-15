package com.itzhong.server.AIEntity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.ai.tool.annotation.ToolParam;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScoreAI {

    @ToolParam(required = false,description = "题目id")
    private Long questionId;

    @ToolParam(required = false,description = "学生在该题目得到的分数")
    private BigDecimal score;
}
