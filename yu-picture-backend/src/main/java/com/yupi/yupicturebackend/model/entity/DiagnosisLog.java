package com.yupi.yupicturebackend.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * AI诊断日志
 * @TableName diagnosis_log
 */
@TableName(value = "diagnosis_log")
@Data
public class DiagnosisLog implements Serializable {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联的图片ID (picture表)
     */
    @TableField("picture_id")
    private Long pictureId;

    /**
     * 发起诊断的用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 使用的AI模型ID (ai_model表)
     */
    @TableField("model_id")
    private Long modelId;

    /**
     * 识别出的原始标签 (如: Tomato___Early_blight)
     */
    @TableField("result_label")
    private String resultLabel;

    /**
     * 识别结果中文名称 (如: 番茄早疫病)
     */
    @TableField("result_label_cn")
    private String resultLabelCn;

    /**
     * 置信度 (0.0000 - 1.0000)
     */
    private BigDecimal confidence;

    /**
     * AI服务返回的原始JSON
     */
    @TableField("raw_response")
    private String rawResponse;

    /**
     * 处理耗时(毫秒)
     */
    @TableField("processing_time")
    private Integer processingTime;

    /**
     * 用户反馈: 0-不准, 1-准确
     */
    @TableField("user_feedback")
    private Integer userFeedback;

    /**
     * 用户反馈备注
     */
    @TableField("feedback_note")
    private String feedbackNote;

    /**
     * 诊断时间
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

