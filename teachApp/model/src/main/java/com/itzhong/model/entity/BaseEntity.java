package com.itzhong.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class BaseEntity implements Serializable {

    @Schema(description = "主键")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "创建时间")
    @TableField(value = "created_at",fill = FieldFill.INSERT)
    private Date createdAt;

    @Schema(description = "更新时间")
    @TableField(value = "updated_at",fill = FieldFill.UPDATE)
    @JsonIgnore
    private Date updatedAt;

    @Schema(description = "逻辑删除")
    @TableLogic
    @TableField("delete_id")
    @JsonIgnore
    private Byte deleteId;

}