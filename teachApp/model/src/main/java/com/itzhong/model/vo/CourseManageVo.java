package com.itzhong.model.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.util.Date;

@Data
@ExcelIgnoreUnannotated
public class CourseManageVo{

    private Long id;

    @ExcelProperty("课件名称")
    private String name;

    @ExcelProperty("学科")
    private String SubjectName;

    @ExcelProperty("资源名称")
    private String documentName;

    @ExcelProperty("创建时间")
    @DateTimeFormat
    private Date createAt;

    @ExcelProperty("更新时间")
    @DateTimeFormat
    private Date updateAt;

    @ExcelProperty("发布者")
    private String publisherName;

    /**
     * 教学目标（JSON格式）
     */
    @ExcelProperty("教学目标")
    private String teachingGoals;

    /**
     * 教学内容结构（JSON格式）
     */
    @ExcelProperty("教学内容结构")
    private String contentStructure;

    /**
     * 时间分布建议（JSON格式）
     */
    @ExcelProperty("时间分布建议")
    private String timeDistribution;

    /**
     * 项目任务建议（JSON格式）
     */
    @ExcelProperty("项目任务建议")
    private String projectTasks;


}
