package com.itzhong.model.dto;

import lombok.Data;


@Data
public class CourseDto {
    @Override
    public String toString() {
        return "CourseDto{" +
                "  subject_id=" + subject_id +
                ", documentId='" + documentId + '\'' +
                ", name='" + name + '\'' +
                '}';
    }

    private Long userId;

    private String name;

    private String document;


    /**
     * 对应专业ID
     */
    private Long subject_id;

    /**
     * 对应文档ID
     */
    private Long documentId;

}
