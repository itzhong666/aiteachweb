package com.itzhong.model.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HomeworkEvaluationsVo {

    /**
     * 用户ID
     */
    private Long userId;

    private String realName;

    private String className;

    private String majorName;

    /**
     * 作业ID
     */
    private Long homeworkId;

    /**
     * 评分，例如 95.5 分
     */
    private BigDecimal score;


}
