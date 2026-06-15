package com.itzhong.model.vo;

import com.baomidou.mybatisplus.annotation.TableName;
import com.itzhong.model.entity.Questions;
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
@TableName("true_false_questions")
public class TrueFalseQuestionsVo extends Questions {

    private Byte correctAnswer;

}
