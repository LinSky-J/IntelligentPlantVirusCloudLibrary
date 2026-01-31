package com.yupi.yupicturebackend.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * AI模型VO（返回给前端的模型信息）
 */
@Data
public class AiModelVO implements Serializable {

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
     * 模型类型: classification（分类）, detection（检测）
     */
    private String modelType;

    /**
     * 支持的类别数量
     */
    private Integer classCount;

    /**
     * 模型简介
     */
    private String description;

    /**
     * 状态: 0-禁用, 1-启用
     */
    private Integer status;

    /**
     * 是否为默认模型
     */
    private Integer isDefault;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 支持的植物/病害类别列表（中文）
     */
    private List<String> supportedLabels;

    private static final long serialVersionUID = 1L;
}






