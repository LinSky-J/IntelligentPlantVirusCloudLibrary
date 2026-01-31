package com.yupi.yupicturebackend.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 诊断结果视图对象
 */
@Data
public class DiagnosisVO implements Serializable {

    /**
     * 诊断日志ID
     */
    private Long id;

    /**
     * 图片ID
     */
    private Long pictureId;

    /**
     * 模型ID
     */
    private Long modelId;

    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 识别结果标签（英文）
     */
    private String resultLabel;

    /**
     * 识别结果中文名称
     */
    private String resultLabelCn;

    /**
     * 置信度
     */
    private BigDecimal confidence;

    /**
     * 处理耗时（毫秒）
     */
    private Integer processingTime;

    /**
     * 诊断时间
     */
    private Date createTime;

    /**
     * 防治建议列表
     */
    private List<TreatmentSuggestion> treatmentSuggestions;

    /**
     * 用户反馈
     */
    private Integer userFeedback;

    /**
     * 用户反馈备注
     */
    private String feedbackNote;

    /**
     * 防治建议详情
     */
    @Data
    public static class TreatmentSuggestion implements Serializable {
        /**
         * 建议类型：prevention（预防）、treatment（治疗）、management（管理）
         */
        private String type;

        /**
         * 建议标题
         */
        private String title;

        /**
         * 建议内容
         */
        private String content;

        /**
         * 优先级：1-高，2-中，3-低
         */
        private Integer priority;
    }

    private static final long serialVersionUID = 1L;
}








