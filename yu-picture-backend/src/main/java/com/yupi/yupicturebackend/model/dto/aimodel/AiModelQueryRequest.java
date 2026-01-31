package com.yupi.yupicturebackend.model.dto.aimodel;

import com.yupi.yupicturebackend.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 查询AI模型请求
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AiModelQueryRequest extends PageRequest implements Serializable {

    /**
     * 模型名称（模糊搜索）
     */
    private String modelName;

    /**
     * 模型类型
     */
    private String modelType;

    /**
     * 状态
     */
    private Integer status;

    private static final long serialVersionUID = 1L;
}






