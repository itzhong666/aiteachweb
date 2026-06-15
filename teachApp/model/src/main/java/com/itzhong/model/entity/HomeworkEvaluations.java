package com.itzhong.model.entity;

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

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
    public class HomeworkEvaluations extends BaseEntity{

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 作业ID
     */
    private Long homeworkId;

    /**
     * 评分，例如 95.5 分
     */
    private BigDecimal score;

    /**
     * 评语内容
     */
    private String comment;

}
