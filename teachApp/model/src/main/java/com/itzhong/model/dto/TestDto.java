package com.itzhong.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TestDto {

    private Long homeworkId;

    private String userNeed;

    private Long userId;
}
