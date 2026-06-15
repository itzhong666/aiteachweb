package com.itzhong.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseQuery {

    private Long subjectId;

    private Integer current;

    private Integer size;
}
