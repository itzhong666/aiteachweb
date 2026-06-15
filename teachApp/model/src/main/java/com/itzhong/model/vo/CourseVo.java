package com.itzhong.model.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class CourseVo {

    private Long id;

    private String name;

    private String SubjectName;

    private String documentName;


}
