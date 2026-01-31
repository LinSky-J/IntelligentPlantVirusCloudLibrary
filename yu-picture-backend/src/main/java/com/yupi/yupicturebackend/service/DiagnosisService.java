package com.yupi.yupicturebackend.service;

import com.yupi.yupicturebackend.model.dto.diagnosis.DiagnosisRequest;
import com.yupi.yupicturebackend.model.entity.User;
import com.yupi.yupicturebackend.model.vo.DiagnosisVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 诊断服务接口
 */
public interface DiagnosisService {

    /**
     * 诊断植物叶片病毒（上传图片并诊断）
     *
     * @param file 图片文件
     * @param diagnosisRequest 诊断请求
     * @param loginUser 登录用户
     * @return 诊断结果
     */
    DiagnosisVO diagnose(MultipartFile file, DiagnosisRequest diagnosisRequest, User loginUser);

    /**
     * 诊断已上传的图片
     *
     * @param pictureId 图片ID
     * @param diagnosisRequest 诊断请求
     * @param loginUser 登录用户
     * @return 诊断结果
     */
    DiagnosisVO diagnoseByPictureId(Long pictureId, DiagnosisRequest diagnosisRequest, User loginUser);

    /**
     * 提交用户反馈
     *
     * @param logId 诊断日志ID
     * @param feedback 反馈：0-不准，1-准确
     * @param feedbackNote 反馈备注
     * @param loginUser 登录用户
     * @return 是否成功
     */
    Boolean submitFeedback(Long logId, Integer feedback, String feedbackNote, User loginUser);
}

