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
 * 学校信息表
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@Data
@TableName("school")
public class School extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 学校名称，必须唯一
     */
    private String schoolName;

    /**
     * 学校类型: 0-小学, 1-初中, 2-高中, 3-大学, 4-其他
     */
    private Integer schoolType;

}
