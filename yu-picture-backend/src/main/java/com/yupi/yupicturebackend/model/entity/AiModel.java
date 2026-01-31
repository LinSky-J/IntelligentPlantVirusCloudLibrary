package com.yupi.yupicturebackend.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * AI模型管理
 * @TableName ai_model
 */
@TableName(value = "ai_model")
@Data
public class AiModel implements Serializable {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 模型名称 (如: 植物病害通用模型v1.2)
     */
    @TableField("model_name")
    private String modelName;

    /**
     * 模型版本号
     */
    @TableField("model_version")
    private String modelVersion;

    /**
     * 模型类型: classification, detection
     */
    @TableField("model_type")
    private String modelType;

    /**
     * 模型权重文件路径 (.pt 或 .onnx)
     */
    @TableField("model_path")
    private String modelPath;

    /**
     * 支持的类别数量 (如: 38)
     */
    @TableField("class_count")
    private Integer classCount;

    /**
     * 类别标签列表 (JSON数组, e.g., ["Apple___Black_rot", "Tomato___healthy"])
     */
    @TableField("class_labels")
    private String classLabels;

    /**
     * 模型简介
     */
    private String description;

    /**
     * 状态: 0-禁用, 1-启用
     */
    private Integer status;

    /**
     * 是否为默认模型: 0-否, 1-是
     */
    @TableField("is_default")
    private Integer isDefault;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;

    /**
     * 是否删除
     */
    @TableLogic
    @TableField("is_delete")
    private Integer isDelete;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}

