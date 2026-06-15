package com.itzhong.server.AIEntity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.Serializable;
import java.util.Date;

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
@AllArgsConstructor
@NoArgsConstructor
public class CourseLessonPlanAI implements Serializable {

    private static final long serialVersionUID = 1L;

    @ToolParam(required = false, description = "课件名称")
    private String name;

    /**
     * 创建用户ID
     */
    @ToolParam(required = false, description = "创建用户ID")
    private Long userId;

    /**
     * 对应专业ID
     */
    @ToolParam(required = false, description = "对应学科ID")
    private Long subjectId;

    /**
     * 对应文档ID
     */
    @ToolParam(required = false, description = "对应文档ID")
    private String documentId;

    /**
     * 教学目标（JSON格式）
     */
    @ToolParam(required = false, description = "教学目标")
    private String teachingGoals;

    /**
     * 教学内容结构（JSON格式）
     */
    @ToolParam(required = false, description = "教学内容结构")
    private String contentStructure;

    /**
     * 时间分布建议（JSON格式）
     */
    @ToolParam(required = false, description = "时间分布建议")
    private String timeDistribution;

    /**
     * 项目任务建议（JSON格式）
     */
    @ToolParam(required = false, description = "项目任务建议")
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
