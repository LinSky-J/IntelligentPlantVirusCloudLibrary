package com.yupi.yupicturebackend.model.dto.aimodel;

import lombok.Data;

import java.io.Serializable;

/**
 * 更新AI模型请求
 */
@Data
public class AiModelUpdateRequest implements Serializable {

    /**
     * 模型ID
     */
    private Long id;

    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 模型版本号
     */
    private String modelVersion;

    /**
     * 模型类型
     */
    private String modelType;

    /**
     * 模型权重文件路径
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

    private static final long serialVersionUID = 1L;
}






