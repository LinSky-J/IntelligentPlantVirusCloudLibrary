package com.yupi.yupicturebackend.model.dto.diagnosis;

import lombok.Data;

import java.io.Serializable;

/**
 * 植物叶片病毒诊断请求
 *
 * @author
 */
@Data
public class DiagnosisRequest implements Serializable {

    /**
     * 图片ID（如果已上传）
     */
    private Long pictureId;

    /**
     * 模型ID（可选，不传则使用默认模型）
     */
    private Long modelId;

    /**
     * 植物类型（可选，如：番茄、苹果等）
     */
    private String plantType;

    /**
     * 空间ID（可选）
     */
    private Long spaceId;

    private static final long serialVersionUID = 1L;
}

