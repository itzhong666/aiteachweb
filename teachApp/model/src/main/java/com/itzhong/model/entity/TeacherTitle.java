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
 * 教师职称信息表
 * </p>
 *
 * @author itzhong
 * @since 2025-05-26
 */
@Data
@TableName("teacher_title")
public class TeacherTitle extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 职称名称，如助教、讲师等
     */
    private String titleName;


}
