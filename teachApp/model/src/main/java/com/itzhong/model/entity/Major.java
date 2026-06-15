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
 * 大学专业信息表
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@Data
@TableName("major")
public class Major extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 专业名称
     */
    private String majorName;

    /**
     * 院系ID，对应到院系信息表中的department_id
     */
    private Integer departmentId;

}
