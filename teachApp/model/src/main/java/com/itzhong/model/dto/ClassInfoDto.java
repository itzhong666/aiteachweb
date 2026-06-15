package com.itzhong.model.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author itzhong
 * @since 2025-06-11
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("class")
public class ClassInfoDto {

    private Long id;

    /**
     * 课件名称
     */
    @TableField("name")
    private String name;

    /**
     * 课件描述
     */
    @TableField("description")
    private String description;

    /**
     * 专业ID
     */
    @TableField("subject_id")
    private Long subject_id;


}
