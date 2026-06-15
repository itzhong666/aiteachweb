package com.itzhong.model.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import com.itzhong.model.entity.BaseEntity;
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
public class HomeworkDto  {

    private Long id;

    /**
     * 作业名称
     */
    private String name;

    /**
     * 作业描述（可为空）
     */
    private String description;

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
