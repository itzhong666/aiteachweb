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
public class Questions extends BaseEntity {

    /**
     * 题目类型: 1=选择题, 2=判断题, 3=简答题, 4=填空题
     */
    private Integer questionType;

    /**
     * 题干内容
     */
    private String content;

    /**
     * 题目分值
     */
    private BigDecimal score;

    /**
     * 难度等级（1~5）
     */
    private Integer difficulty;



    private Long homeworkId;

    private Long innerId;

}
