package com.itzhong.model.vo;

import lombok.Data;

@Data
public class MyStudentVo extends MyVo{

    private Long id;

    /**
     * 用户的专业（适用于学生）
     */
    private String majorName;

}
