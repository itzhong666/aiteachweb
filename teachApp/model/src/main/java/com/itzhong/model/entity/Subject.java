package com.itzhong.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 学科信息表
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@Data
@TableName("subject")
public class Subject extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 学科名称，如数学、语文等
     */
    private String subjectName;

}
