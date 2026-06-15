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
 * 年级信息表
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@Data
@TableName("grade")
public class Grade extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 年级名称，如小一上、大一下等
     */
    private String gradeName;

    private Integer schoolTypeId;

}
