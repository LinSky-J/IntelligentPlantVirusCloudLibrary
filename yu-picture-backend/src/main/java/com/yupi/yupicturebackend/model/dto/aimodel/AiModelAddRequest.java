package com.yupi.yupicturebackend.model.dto.aimodel;

import lombok.Data;

import java.io.Serializable;

/**
 * 添加AI模型请求
 */
@Data
public class AiModelAddRequest implements Serializable {

    /**
     * 模型名称 (如: 植物病害通用模型v1.2)
     */
    private String modelName;

    /**
     * 模型版本号
     */
    private String modelVersion;

    /**
     * 模型类型: classification（分类）, detection（检测）
     */
    private String modelType;

    /**
     * 模型权重文件路径 (.pt 或 .onnx)
     */
    private String modelPath;

    /**
     * 支持的类别数量
     */
    private Integer classCount;

    /**
     * 类别标签列表 (JSON数组)
     */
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
    private Integer isDefault;

    private static final long serialVersionUID = 1L;
}






