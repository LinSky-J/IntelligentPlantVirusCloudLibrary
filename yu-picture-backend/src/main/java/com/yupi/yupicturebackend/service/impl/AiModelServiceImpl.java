package com.yupi.yupicturebackend.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.yupi.yupicturebackend.exception.BusinessException;
import com.yupi.yupicturebackend.exception.ErrorCode;
import com.yupi.yupicturebackend.exception.ThrowUtils;
import com.yupi.yupicturebackend.mapper.AiModelMapper;
import com.yupi.yupicturebackend.model.entity.AiModel;
import com.yupi.yupicturebackend.model.vo.AiModelVO;
import com.yupi.yupicturebackend.service.AiModelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * AI模型服务实现类
 */
@Slf4j
@Service
public class AiModelServiceImpl extends ServiceImpl<AiModelMapper, AiModel> implements AiModelService {

    private static final String CACHE_KEY_AVAILABLE_MODELS = "yupicture:aimodel:available_list";
    private static final String CACHE_KEY_DEFAULT_MODEL = "yupicture:aimodel:default";
    private static final int CACHE_EXPIRE_SECONDS = 600; // 10分钟

    /**
     * 本地缓存 - 可用模型列表
     */
    private final Cache<String, List<AiModelVO>> LOCAL_MODEL_LIST_CACHE = Caffeine.newBuilder()
            .initialCapacity(1)
            .maximumSize(10)
            .expireAfterWrite(Duration.ofMinutes(5))
            .build();

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public List<AiModelVO> listAvailableModels() {
        // 1. 先从本地缓存获取
        List<AiModelVO> cachedList = LOCAL_MODEL_LIST_CACHE.getIfPresent(CACHE_KEY_AVAILABLE_MODELS);
        if (cachedList != null) {
            return cachedList;
        }

        // 2. 从 Redis 获取
        try {
            String jsonValue = stringRedisTemplate.opsForValue().get(CACHE_KEY_AVAILABLE_MODELS);
            if (StrUtil.isNotBlank(jsonValue)) {
                List<AiModelVO> redisList = JSONUtil.toList(jsonValue, AiModelVO.class);
                LOCAL_MODEL_LIST_CACHE.put(CACHE_KEY_AVAILABLE_MODELS, redisList);
                return redisList;
            }
        } catch (Exception e) {
            log.warn("从Redis获取模型列表缓存失败", e);
        }

        // 3. 从数据库查询
        LambdaQueryWrapper<AiModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiModel::getStatus, 1)
                .eq(AiModel::getIsDelete, 0)
                .orderByDesc(AiModel::getIsDefault)
                .orderByDesc(AiModel::getCreateTime);
        List<AiModel> modelList = this.list(wrapper);

        List<AiModelVO> voList = modelList.stream()
                .map(this::getModelVO)
                .collect(Collectors.toList());

        // 4. 缓存结果
        LOCAL_MODEL_LIST_CACHE.put(CACHE_KEY_AVAILABLE_MODELS, voList);
        try {
            stringRedisTemplate.opsForValue().set(
                    CACHE_KEY_AVAILABLE_MODELS,
                    JSONUtil.toJsonStr(voList),
                    CACHE_EXPIRE_SECONDS,
                    TimeUnit.SECONDS
            );
        } catch (Exception e) {
            log.warn("缓存模型列表到Redis失败", e);
        }

        return voList;
    }

    @Override
    public AiModel getDefaultModel() {
        // 从缓存获取
        try {
            String jsonValue = stringRedisTemplate.opsForValue().get(CACHE_KEY_DEFAULT_MODEL);
            if (StrUtil.isNotBlank(jsonValue)) {
                return JSONUtil.toBean(jsonValue, AiModel.class);
            }
        } catch (Exception e) {
            log.warn("从Redis获取默认模型缓存失败", e);
        }

        // 从数据库查询
        LambdaQueryWrapper<AiModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiModel::getIsDefault, 1)
                .eq(AiModel::getStatus, 1)
                .eq(AiModel::getIsDelete, 0)
                .last("LIMIT 1");
        AiModel model = this.getOne(wrapper);

        // 缓存结果
        if (model != null) {
            try {
                stringRedisTemplate.opsForValue().set(
                        CACHE_KEY_DEFAULT_MODEL,
                        JSONUtil.toJsonStr(model),
                        CACHE_EXPIRE_SECONDS,
                        TimeUnit.SECONDS
                );
            } catch (Exception e) {
                log.warn("缓存默认模型到Redis失败", e);
            }
        }

        return model;
    }

    @Override
    public AiModel getAvailableModelById(Long modelId) {
        if (modelId == null || modelId <= 0) {
            return null;
        }
        AiModel model = this.getById(modelId);
        if (model == null || model.getStatus() != 1 || model.getIsDelete() != 0) {
            return null;
        }
        return model;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setDefaultModel(Long modelId) {
        ThrowUtils.throwIf(modelId == null || modelId <= 0, ErrorCode.PARAMS_ERROR);

        // 检查模型是否存在且可用
        AiModel model = this.getById(modelId);
        ThrowUtils.throwIf(model == null, ErrorCode.NOT_FOUND_ERROR, "模型不存在");
        ThrowUtils.throwIf(model.getStatus() != 1, ErrorCode.PARAMS_ERROR, "模型已禁用，无法设为默认");

        // 先将所有模型的 isDefault 设为 0
        LambdaUpdateWrapper<AiModel> resetWrapper = new LambdaUpdateWrapper<>();
        resetWrapper.set(AiModel::getIsDefault, 0)
                .eq(AiModel::getIsDefault, 1);
        this.update(resetWrapper);

        // 设置指定模型为默认
        model.setIsDefault(1);
        boolean result = this.updateById(model);

        // 清除缓存
        clearModelCache();

        return result;
    }

    @Override
    public Long addModel(AiModel aiModel) {
        // 参数校验
        ThrowUtils.throwIf(StrUtil.isBlank(aiModel.getModelName()), ErrorCode.PARAMS_ERROR, "模型名称不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(aiModel.getModelVersion()), ErrorCode.PARAMS_ERROR, "模型版本不能为空");
        ThrowUtils.throwIf(StrUtil.isBlank(aiModel.getModelPath()), ErrorCode.PARAMS_ERROR, "模型路径不能为空");

        // 检查版本号是否重复
        LambdaQueryWrapper<AiModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiModel::getModelVersion, aiModel.getModelVersion())
                .eq(AiModel::getIsDelete, 0);
        long count = this.count(wrapper);
        ThrowUtils.throwIf(count > 0, ErrorCode.PARAMS_ERROR, "模型版本号已存在");

        // 设置默认值
        if (aiModel.getStatus() == null) {
            aiModel.setStatus(1);
        }
        if (aiModel.getIsDefault() == null) {
            aiModel.setIsDefault(0);
        }
        if (StrUtil.isBlank(aiModel.getModelType())) {
            aiModel.setModelType("classification");
        }

        boolean result = this.save(aiModel);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR, "添加模型失败");

        // 清除缓存
        clearModelCache();

        return aiModel.getId();
    }

    @Override
    public boolean updateModel(AiModel aiModel) {
        ThrowUtils.throwIf(aiModel.getId() == null || aiModel.getId() <= 0, ErrorCode.PARAMS_ERROR);

        // 检查模型是否存在
        AiModel existModel = this.getById(aiModel.getId());
        ThrowUtils.throwIf(existModel == null, ErrorCode.NOT_FOUND_ERROR, "模型不存在");

        // 如果修改了版本号，检查是否重复
        if (StrUtil.isNotBlank(aiModel.getModelVersion()) 
                && !aiModel.getModelVersion().equals(existModel.getModelVersion())) {
            LambdaQueryWrapper<AiModel> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AiModel::getModelVersion, aiModel.getModelVersion())
                    .eq(AiModel::getIsDelete, 0)
                    .ne(AiModel::getId, aiModel.getId());
            long count = this.count(wrapper);
            ThrowUtils.throwIf(count > 0, ErrorCode.PARAMS_ERROR, "模型版本号已存在");
        }

        boolean result = this.updateById(aiModel);

        // 清除缓存
        clearModelCache();

        return result;
    }

    @Override
    public boolean updateModelStatus(Long modelId, Integer status) {
        ThrowUtils.throwIf(modelId == null || modelId <= 0, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(status == null || (status != 0 && status != 1), ErrorCode.PARAMS_ERROR, "状态值无效");

        AiModel model = this.getById(modelId);
        ThrowUtils.throwIf(model == null, ErrorCode.NOT_FOUND_ERROR, "模型不存在");

        // 如果要禁用默认模型，需要先取消默认
        if (status == 0 && model.getIsDefault() == 1) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请先取消默认模型后再禁用");
        }

        model.setStatus(status);
        boolean result = this.updateById(model);

        // 清除缓存
        clearModelCache();

        return result;
    }

    @Override
    public Page<AiModel> listModelByPage(long current, long pageSize) {
        LambdaQueryWrapper<AiModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiModel::getIsDelete, 0)
                .orderByDesc(AiModel::getIsDefault)
                .orderByDesc(AiModel::getCreateTime);
        return this.page(new Page<>(current, pageSize), wrapper);
    }

    @Override
    public AiModelVO getModelVO(AiModel aiModel) {
        if (aiModel == null) {
            return null;
        }
        AiModelVO vo = new AiModelVO();
        vo.setId(aiModel.getId());
        vo.setModelName(aiModel.getModelName());
        vo.setModelVersion(aiModel.getModelVersion());
        vo.setModelType(aiModel.getModelType());
        vo.setClassCount(aiModel.getClassCount());
        vo.setDescription(aiModel.getDescription());
        vo.setStatus(aiModel.getStatus());
        vo.setIsDefault(aiModel.getIsDefault());
        vo.setCreateTime(aiModel.getCreateTime());

        // 解析支持的标签列表
        if (StrUtil.isNotBlank(aiModel.getClassLabels())) {
            try {
                List<String> labels = JSONUtil.toList(aiModel.getClassLabels(), String.class);
                vo.setSupportedLabels(labels);
            } catch (Exception e) {
                vo.setSupportedLabels(new ArrayList<>());
            }
        }

        return vo;
    }

    /**
     * 清除模型相关缓存
     */
    private void clearModelCache() {
        LOCAL_MODEL_LIST_CACHE.invalidateAll();
        try {
            stringRedisTemplate.delete(CACHE_KEY_AVAILABLE_MODELS);
            stringRedisTemplate.delete(CACHE_KEY_DEFAULT_MODEL);
        } catch (Exception e) {
            log.warn("清除Redis模型缓存失败", e);
        }
    }
}






