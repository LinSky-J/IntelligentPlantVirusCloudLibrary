package com.yupi.yupicturebackend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yupi.yupicturebackend.annotation.AuthCheck;
import com.yupi.yupicturebackend.common.BaseResponse;
import com.yupi.yupicturebackend.common.DeleteRequest;
import com.yupi.yupicturebackend.common.ResultUtils;
import com.yupi.yupicturebackend.constant.UserConstant;
import com.yupi.yupicturebackend.exception.ErrorCode;
import com.yupi.yupicturebackend.exception.ThrowUtils;
import com.yupi.yupicturebackend.model.dto.aimodel.AiModelAddRequest;
import com.yupi.yupicturebackend.model.dto.aimodel.AiModelQueryRequest;
import com.yupi.yupicturebackend.model.dto.aimodel.AiModelUpdateRequest;
import com.yupi.yupicturebackend.model.entity.AiModel;
import com.yupi.yupicturebackend.model.vo.AiModelVO;
import com.yupi.yupicturebackend.service.AiModelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * AI模型管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/ai-model")
public class AiModelController {

    @Resource
    private AiModelService aiModelService;

    // ==================== 用户接口 ====================

    /**
     * 获取可用模型列表（用户选择模型时使用）
     */
    @GetMapping("/list/available")
    public BaseResponse<List<AiModelVO>> listAvailableModels() {
        List<AiModelVO> modelList = aiModelService.listAvailableModels();
        return ResultUtils.success(modelList);
    }

    /**
     * 获取默认模型信息
     */
    @GetMapping("/default")
    public BaseResponse<AiModelVO> getDefaultModel() {
        AiModel defaultModel = aiModelService.getDefaultModel();
        ThrowUtils.throwIf(defaultModel == null, ErrorCode.NOT_FOUND_ERROR, "未配置默认模型");
        return ResultUtils.success(aiModelService.getModelVO(defaultModel));
    }

    /**
     * 根据ID获取模型信息
     */
    @GetMapping("/get/vo")
    public BaseResponse<AiModelVO> getModelVOById(@RequestParam Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        AiModel model = aiModelService.getAvailableModelById(id);
        ThrowUtils.throwIf(model == null, ErrorCode.NOT_FOUND_ERROR, "模型不存在或已禁用");
        return ResultUtils.success(aiModelService.getModelVO(model));
    }

    // ==================== 管理员接口 ====================

    /**
     * 添加模型（管理员）
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addModel(@RequestBody AiModelAddRequest addRequest) {
        ThrowUtils.throwIf(addRequest == null, ErrorCode.PARAMS_ERROR);
        
        AiModel aiModel = new AiModel();
        BeanUtils.copyProperties(addRequest, aiModel);
        
        Long modelId = aiModelService.addModel(aiModel);
        return ResultUtils.success(modelId);
    }

    /**
     * 更新模型信息（管理员）
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateModel(@RequestBody AiModelUpdateRequest updateRequest) {
        ThrowUtils.throwIf(updateRequest == null || updateRequest.getId() == null, ErrorCode.PARAMS_ERROR);
        
        AiModel aiModel = new AiModel();
        BeanUtils.copyProperties(updateRequest, aiModel);
        
        boolean result = aiModelService.updateModel(aiModel);
        return ResultUtils.success(result);
    }

    /**
     * 删除模型（管理员）
     */
    @PostMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteModel(@RequestBody DeleteRequest deleteRequest) {
        ThrowUtils.throwIf(deleteRequest == null || deleteRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);
        
        boolean result = aiModelService.removeById(deleteRequest.getId());
        return ResultUtils.success(result);
    }

    /**
     * 设置默认模型（管理员）
     */
    @PostMapping("/set-default")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> setDefaultModel(@RequestParam Long modelId) {
        ThrowUtils.throwIf(modelId == null || modelId <= 0, ErrorCode.PARAMS_ERROR);
        boolean result = aiModelService.setDefaultModel(modelId);
        return ResultUtils.success(result);
    }

    /**
     * 启用/禁用模型（管理员）
     */
    @PostMapping("/update-status")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateModelStatus(
            @RequestParam Long modelId,
            @RequestParam Integer status) {
        boolean result = aiModelService.updateModelStatus(modelId, status);
        return ResultUtils.success(result);
    }

    /**
     * 分页查询模型列表（管理员）
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<AiModel>> listModelByPage(@RequestBody AiModelQueryRequest queryRequest) {
        long current = queryRequest.getCurrent();
        long pageSize = queryRequest.getPageSize();
        Page<AiModel> modelPage = aiModelService.listModelByPage(current, pageSize);
        return ResultUtils.success(modelPage);
    }

    /**
     * 根据ID获取模型详情（管理员）
     */
    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<AiModel> getModelById(@RequestParam Long id) {
        ThrowUtils.throwIf(id == null || id <= 0, ErrorCode.PARAMS_ERROR);
        AiModel model = aiModelService.getById(id);
        ThrowUtils.throwIf(model == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(model);
    }
}

