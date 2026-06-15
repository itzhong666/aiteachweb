package com.itzhong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author itzhong
 * @since 2025-06-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("course_lesson_plan")
public class CourseLessonPlan {


    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 创建用户ID
     */
    private Long userId;


    /**
     * 对应专业ID
     */
    @TableField("subject_id")
    private Long subjectId;

    /**
     * 对应文档ID
     */
    private String documentId;


    private String name;
    /**
     * 教学目标（JSON格式）
     */
    private String teachingGoals;

    /**
     * 教学内容结构（JSON格式）
     */
    private String contentStructure;

    /**
     * 时间分布建议（JSON格式）
     */
    private String timeDistribution;

    /**
     * 项目任务建议（JSON格式）
     */
    private String projectTasks;

    @Schema(description = "创建时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    @JsonIgnore
    private Date createdAt;

    @Schema(description = "更新时间")
    @TableField(value = "updated_at",fill = FieldFill.UPDATE)
    @JsonIgnore
    private Date updatedAt;

    /**
     * 软删除标志：0=未删，1=已删
     */
    @Schema(description = "逻辑删除")
    @TableLogic
    @TableField("delete_id")
    @JsonIgnore
    private Integer deleteId;



}
