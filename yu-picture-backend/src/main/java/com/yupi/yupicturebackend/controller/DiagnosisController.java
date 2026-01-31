package com.yupi.yupicturebackend.controller;

import com.yupi.yupicturebackend.common.BaseResponse;
import com.yupi.yupicturebackend.common.ResultUtils;
import com.yupi.yupicturebackend.exception.ErrorCode;
import com.yupi.yupicturebackend.exception.ThrowUtils;
import com.yupi.yupicturebackend.model.dto.diagnosis.DiagnosisRequest;
import com.yupi.yupicturebackend.model.entity.User;
import com.yupi.yupicturebackend.model.vo.DiagnosisVO;
import com.yupi.yupicturebackend.service.DiagnosisService;
import com.yupi.yupicturebackend.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 植物叶片病毒诊断控制器
 *
 * @author
 */
@Slf4j
@RestController
@RequestMapping("/diagnosis")
public class DiagnosisController {

    @Resource
    private DiagnosisService diagnosisService;

    @Resource
    private UserService userService;

    /**
     * 上传图片并诊断
     *
     * @param file 图片文件
     * @param modelId 模型ID（可选）
     * @param plantType 植物类型（可选）
     * @param request HTTP请求
     * @return 诊断结果
     */
    @PostMapping("/upload")
    public BaseResponse<DiagnosisVO> diagnoseByUpload(
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "modelId", required = false) Long modelId,
            @RequestParam(value = "plantType", required = false) String plantType,
            HttpServletRequest request) {
        ThrowUtils.throwIf(file == null || file.isEmpty(), ErrorCode.PARAMS_ERROR, "图片文件不能为空");

        User loginUser = userService.getLoginUser(request);
        DiagnosisRequest diagnosisRequest = new DiagnosisRequest();
        diagnosisRequest.setModelId(modelId);
        diagnosisRequest.setPlantType(plantType);

        DiagnosisVO diagnosisVO = diagnosisService.diagnose(file, diagnosisRequest, loginUser);
        return ResultUtils.success(diagnosisVO);
    }

    /**
     * 诊断已上传的图片
     *
     * @param diagnosisRequest 诊断请求
     * @param request HTTP请求
     * @return 诊断结果
     */
    @PostMapping("/picture")
    public BaseResponse<DiagnosisVO> diagnoseByPictureId(
            @RequestBody DiagnosisRequest diagnosisRequest,
            HttpServletRequest request) {
        ThrowUtils.throwIf(diagnosisRequest == null || diagnosisRequest.getPictureId() == null,
                ErrorCode.PARAMS_ERROR, "参数错误");

        User loginUser = userService.getLoginUser(request);
        DiagnosisVO diagnosisVO = diagnosisService.diagnoseByPictureId(
                diagnosisRequest.getPictureId(), 
                diagnosisRequest, 
                loginUser);
        return ResultUtils.success(diagnosisVO);
    }

    /**
     * 提交用户反馈
     *
     * @param logId 诊断日志ID
     * @param feedback 反馈：0-不准，1-准确
     * @param feedbackNote 反馈备注
     * @param request HTTP请求
     * @return 是否成功
     */
    @PostMapping("/feedback")
    public BaseResponse<Boolean> submitFeedback(
            @RequestParam("logId") Long logId,
            @RequestParam("feedback") Integer feedback,
            @RequestParam(value = "feedbackNote", required = false) String feedbackNote,
            HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        Boolean result = diagnosisService.submitFeedback(logId, feedback, feedbackNote, loginUser);
        return ResultUtils.success(result);
    }
}

