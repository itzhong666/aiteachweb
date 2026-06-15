package com.itzhong.model.vo;

import lombok.Data;

@Data
public class MyVo {


    private Long id;

    private String realName;

    /**
     * 学工号，唯一
     */
    private String workId;


    /**
     * 学校的数字标识符，表示用户所属学校
     */
    private String schoolName;

}
