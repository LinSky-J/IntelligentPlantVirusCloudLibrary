package com.yupi.yupicturebackend.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yupi.yupicturebackend.model.entity.AiModel;
import com.yupi.yupicturebackend.model.vo.AiModelVO;

import java.util.List;

/**
 * AI模型服务接口
 */
public interface AiModelService extends IService<AiModel> {

    /**
     * 获取所有可用模型列表（供用户选择）
     *
     * @return 可用模型列表
     */
    List<AiModelVO> listAvailableModels();

    /**
     * 获取默认模型
     *
     * @return 默认模型
     */
    AiModel getDefaultModel();

    /**
     * 根据ID获取模型（需校验状态）
     *
     * @param modelId 模型ID
     * @return 模型信息，如果不存在或已禁用返回null
     */
    AiModel getAvailableModelById(Long modelId);

    /**
     * 设置默认模型
     *
     * @param modelId 模型ID
     * @return 是否成功
     */
    boolean setDefaultModel(Long modelId);

    /**
     * 添加新模型
     *
     * @param aiModel 模型信息
     * @return 模型ID
     */
    Long addModel(AiModel aiModel);

    /**
     * 更新模型信息
     *
     * @param aiModel 模型信息
     * @return 是否成功
     */
    boolean updateModel(AiModel aiModel);

    /**
     * 启用/禁用模型
     *
     * @param modelId 模型ID
     * @param status  状态：0-禁用，1-启用
     * @return 是否成功
     */
    boolean updateModelStatus(Long modelId, Integer status);

    /**
     * 分页查询模型（管理员使用）
     *
     * @param current  当前页
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Page<AiModel> listModelByPage(long current, long pageSize);

    /**
     * 实体转VO
     *
     * @param aiModel 模型实体
     * @return 模型VO
     */
    AiModelVO getModelVO(AiModel aiModel);
}






