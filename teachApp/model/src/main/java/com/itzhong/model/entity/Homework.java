package com.itzhong.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * <p>
 * 作业信息表
 * </p>
 *
 * @author itzhong
 * @since 2025-06-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("homework")
@AllArgsConstructor
@NoArgsConstructor
public class Homework extends BaseEntity {

    /**
     * 作业名称
     */
    private String name;

    /**
     * 作业描述（可为空）
     */
    private String description;

    /**
     * 发布人ID（对应用户表user.id）
     */
    private Long publisherId;

    /**
     * 关联文档ID（如附件、PDF等资源，可为空）
     */
    private Long documentId;

    /**
     * 学科ID（对应学科表subject.id）
     */
    private Integer subjectId;



    private Double score;

    /**
     * 做题时长要求
     */
    private Integer time;


    private Integer status;

}
