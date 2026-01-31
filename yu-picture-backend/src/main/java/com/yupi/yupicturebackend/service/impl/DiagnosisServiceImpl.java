package com.yupi.yupicturebackend.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.yupi.yupicturebackend.exception.BusinessException;
import com.yupi.yupicturebackend.exception.ErrorCode;
import com.yupi.yupicturebackend.exception.ThrowUtils;
import com.yupi.yupicturebackend.manager.pytorch.PyTorchModelManager;
import com.yupi.yupicturebackend.manager.treatment.TreatmentSuggestionManager;
import com.yupi.yupicturebackend.mapper.DiagnosisLogMapper;
import com.yupi.yupicturebackend.model.dto.diagnosis.DiagnosisRequest;
import com.yupi.yupicturebackend.model.entity.AiModel;
import com.yupi.yupicturebackend.model.entity.DiagnosisLog;
import com.yupi.yupicturebackend.model.entity.Picture;
import com.yupi.yupicturebackend.model.entity.User;
import com.yupi.yupicturebackend.model.vo.DiagnosisVO;
import com.yupi.yupicturebackend.service.DiagnosisService;
import com.yupi.yupicturebackend.service.PictureService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 诊断服务实现类
 * 支持 Redis + Caffeine 二级缓存
 */
@Slf4j
@Service
public class DiagnosisServiceImpl extends ServiceImpl<DiagnosisLogMapper, DiagnosisLog> implements DiagnosisService {

    /**
     * 缓存前缀
     */
    private static final String CACHE_PREFIX_DIAGNOSIS = "yupicture:diagnosis:";
    private static final String CACHE_PREFIX_MODEL = "yupicture:aimodel:";
    
    /**
     * 缓存过期时间（秒）
     */
    private static final int CACHE_EXPIRE_DIAGNOSIS = 3600; // 诊断结果缓存1小时
    private static final int CACHE_EXPIRE_MODEL = 1800; // 模型信息缓存30分钟

    /**
     * 本地缓存 - 诊断结果
     */
    private final Cache<String, DiagnosisVO> LOCAL_DIAGNOSIS_CACHE = Caffeine.newBuilder()
            .initialCapacity(100)
            .maximumSize(1000)
            .expireAfterWrite(Duration.ofMinutes(30))
            .build();

    /**
     * 本地缓存 - AI模型
     */
    private final Cache<String, AiModel> LOCAL_MODEL_CACHE = Caffeine.newBuilder()
            .initialCapacity(10)
            .maximumSize(50)
            .expireAfterWrite(Duration.ofMinutes(10))
            .build();

    @Resource
    private PictureService pictureService;

    @Resource
    private PyTorchModelManager pyTorchModelManager;

    @Resource
    private TreatmentSuggestionManager treatmentSuggestionManager;

    @Resource
    private com.yupi.yupicturebackend.mapper.AiModelMapper aiModelMapper;

    @Resource
    private com.yupi.yupicturebackend.mapper.PictureMapper pictureMapper;

    @Resource
    private com.yupi.yupicturebackend.manager.CosManager cosManager;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DiagnosisVO diagnose(MultipartFile file, DiagnosisRequest diagnosisRequest, User loginUser) {
        // 1. 参数校验
        ThrowUtils.throwIf(file == null || file.isEmpty(), ErrorCode.PARAMS_ERROR, "图片文件不能为空");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NO_AUTH_ERROR);

        // 2. 计算图片内容的 MD5 作为缓存 Key
        String imageHash = null;
        try {
            imageHash = DigestUtils.md5DigestAsHex(file.getBytes());
        } catch (IOException e) {
            log.warn("计算图片MD5失败", e);
        }

        // 3. 尝试从缓存获取诊断结果
        if (imageHash != null) {
            DiagnosisVO cachedResult = getDiagnosisFromCache(imageHash);
            if (cachedResult != null) {
                log.info("命中诊断缓存，imageHash: {}", imageHash);
                return cachedResult;
            }
        }

        // 4. 缓存未命中，执行诊断
        File tempFile = null;
        try {
            // 创建临时文件
            String originalFilename = file.getOriginalFilename();
            String suffix = ".jpg";
            if (originalFilename != null && originalFilename.contains(".")) {
                suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            tempFile = File.createTempFile("diagnosis_", suffix);
            file.transferTo(tempFile);

            // 5. 执行诊断
            DiagnosisVO result = performDiagnosisWithFile(tempFile, diagnosisRequest, loginUser);

            // 6. 缓存诊断结果
            if (imageHash != null && result != null) {
                cacheDiagnosisResult(imageHash, result);
            }

            return result;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("诊断过程异常", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "诊断失败：" + e.getMessage());
        } finally {
            // 清理临时文件
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    /**
     * 从缓存获取诊断结果（二级缓存：本地 -> Redis）
     * 返回时会将processingTime更新为实际的缓存查询耗时
     */
    private DiagnosisVO getDiagnosisFromCache(String imageHash) {
        String cacheKey = CACHE_PREFIX_DIAGNOSIS + imageHash;
        long cacheStartTime = System.currentTimeMillis();
        
        // 1. 先从本地缓存获取
        DiagnosisVO localResult = LOCAL_DIAGNOSIS_CACHE.getIfPresent(cacheKey);
        if (localResult != null) {
            // 更新为缓存查询耗时（本地缓存通常 < 1ms）
            int cacheTime = (int) (System.currentTimeMillis() - cacheStartTime);
            localResult.setProcessingTime(Math.max(cacheTime, 1)); // 至少1ms，避免显示0
            return localResult;
        }
        
        // 2. 本地缓存未命中，从 Redis 获取
        try {
            ValueOperations<String, String> ops = stringRedisTemplate.opsForValue();
            String jsonValue = ops.get(cacheKey);
            if (StrUtil.isNotBlank(jsonValue)) {
                DiagnosisVO redisResult = JSONUtil.toBean(jsonValue, DiagnosisVO.class);
                // 更新为Redis查询耗时（通常 1-5ms）
                int cacheTime = (int) (System.currentTimeMillis() - cacheStartTime);
                redisResult.setProcessingTime(Math.max(cacheTime, 1)); // 至少1ms
                // 写入本地缓存
                LOCAL_DIAGNOSIS_CACHE.put(cacheKey, redisResult);
                return redisResult;
            }
        } catch (Exception e) {
            log.warn("从Redis获取诊断缓存失败", e);
        }
        
        return null;
    }

    /**
     * 缓存诊断结果（同时写入本地缓存和 Redis）
     */
    private void cacheDiagnosisResult(String imageHash, DiagnosisVO result) {
        String cacheKey = CACHE_PREFIX_DIAGNOSIS + imageHash;
        
        // 1. 写入本地缓存
        LOCAL_DIAGNOSIS_CACHE.put(cacheKey, result);
        
        // 2. 写入 Redis（添加随机过期时间防止缓存雪崩）
        try {
            String jsonValue = JSONUtil.toJsonStr(result);
            int expireTime = CACHE_EXPIRE_DIAGNOSIS + RandomUtil.randomInt(0, 300);
            stringRedisTemplate.opsForValue().set(cacheKey, jsonValue, expireTime, TimeUnit.SECONDS);
            log.info("诊断结果已缓存，imageHash: {}", imageHash);
        } catch (Exception e) {
            log.warn("缓存诊断结果到Redis失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DiagnosisVO diagnoseByPictureId(Long pictureId, DiagnosisRequest diagnosisRequest, User loginUser) {
        // 1. 参数校验
        ThrowUtils.throwIf(pictureId == null || pictureId <= 0, ErrorCode.PARAMS_ERROR, "图片ID不能为空");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NO_AUTH_ERROR);

        // 2. 查询图片
        Picture picture = pictureService.getById(pictureId);
        ThrowUtils.throwIf(picture == null, ErrorCode.NOT_FOUND_ERROR, "图片不存在");
        ThrowUtils.throwIf(!picture.getUserId().equals(loginUser.getId()), ErrorCode.NO_AUTH_ERROR, "无权访问该图片");

        // 3. 更新图片状态
        picture.setIsDiagnosisSample(1);
        picture.setDiagnosisStatus(1); // 诊断中
        pictureMapper.updateById(picture);

        // 4. 执行诊断
        return performDiagnosis(picture, diagnosisRequest, loginUser);
    }

    /**
     * 执行诊断（直接使用文件，不需要保存图片记录）
     */
    private DiagnosisVO performDiagnosisWithFile(File imageFile, DiagnosisRequest diagnosisRequest, User loginUser) {
        try {
            // 1. 获取或使用默认模型
            AiModel model = getModel(diagnosisRequest.getModelId());
            ThrowUtils.throwIf(model == null, ErrorCode.NOT_FOUND_ERROR, "模型不存在或已禁用");

            // 2. 调用模型进行推理
            long startTime = System.currentTimeMillis();
            PyTorchModelManager.ModelPredictionResult predictionResult = pyTorchModelManager.predict(
                    imageFile, model.getModelPath());
            int processingTime = (int) (System.currentTimeMillis() - startTime);

            // 3. 获取中文标签名称
            String resultLabelCn = getLabelCn(predictionResult.getLabel(), model);

            // 4. 保存诊断日志（不关联图片）
            DiagnosisLog diagnosisLog = new DiagnosisLog();
            diagnosisLog.setPictureId(0L); // 不关联图片
            diagnosisLog.setUserId(loginUser.getId());
            diagnosisLog.setModelId(model.getId());
            diagnosisLog.setResultLabel(predictionResult.getLabel());
            diagnosisLog.setResultLabelCn(resultLabelCn);
            diagnosisLog.setConfidence(predictionResult.getConfidence());
            diagnosisLog.setProcessingTime(processingTime);
            diagnosisLog.setRawResponse(JSONUtil.toJsonStr(predictionResult.getAllProbabilities()));
            this.save(diagnosisLog);

            // 5. 构建返回结果
            DiagnosisVO diagnosisVO = new DiagnosisVO();
            BeanUtils.copyProperties(diagnosisLog, diagnosisVO);
            diagnosisVO.setModelName(model.getModelName());

            // 6. 获取防治建议
            List<DiagnosisVO.TreatmentSuggestion> suggestions = treatmentSuggestionManager
                    .getTreatmentSuggestions(predictionResult.getLabel());
            diagnosisVO.setTreatmentSuggestions(suggestions);

            return diagnosisVO;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("诊断过程异常", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "诊断失败：" + e.getMessage());
        }
    }

    /**
     * 执行诊断（基于已保存的图片）
     */
    private DiagnosisVO performDiagnosis(Picture picture, DiagnosisRequest diagnosisRequest, User loginUser) {
        try {
            // 1. 获取或使用默认模型
            AiModel model = getModel(diagnosisRequest.getModelId());
            ThrowUtils.throwIf(model == null, ErrorCode.NOT_FOUND_ERROR, "模型不存在或已禁用");

            // 2. 获取图片文件
            File imageFile = getImageFile(picture);
            ThrowUtils.throwIf(imageFile == null || !imageFile.exists(), ErrorCode.NOT_FOUND_ERROR, "图片文件不存在");

            // 3. 调用模型进行推理
            long startTime = System.currentTimeMillis();
            PyTorchModelManager.ModelPredictionResult predictionResult = pyTorchModelManager.predict(
                    imageFile, model.getModelPath());
            int processingTime = (int) (System.currentTimeMillis() - startTime);

            // 4. 获取中文标签名称
            String resultLabelCn = getLabelCn(predictionResult.getLabel(), model);

            // 5. 保存诊断日志
            DiagnosisLog diagnosisLog = new DiagnosisLog();
            diagnosisLog.setPictureId(picture.getId());
            diagnosisLog.setUserId(loginUser.getId());
            diagnosisLog.setModelId(model.getId());
            diagnosisLog.setResultLabel(predictionResult.getLabel());
            diagnosisLog.setResultLabelCn(resultLabelCn);
            diagnosisLog.setConfidence(predictionResult.getConfidence());
            diagnosisLog.setProcessingTime(processingTime);
            diagnosisLog.setRawResponse(JSONUtil.toJsonStr(predictionResult.getAllProbabilities()));
            this.save(diagnosisLog);

            // 6. 更新图片状态
            picture.setDiagnosisStatus(2); // 诊断完成
            picture.setLatestLogId(diagnosisLog.getId());
            pictureMapper.updateById(picture);

            // 7. 构建返回结果
            DiagnosisVO diagnosisVO = new DiagnosisVO();
            BeanUtils.copyProperties(diagnosisLog, diagnosisVO);
            diagnosisVO.setModelName(model.getModelName());
            
            // 8. 获取防治建议
            List<DiagnosisVO.TreatmentSuggestion> suggestions = treatmentSuggestionManager
                    .getTreatmentSuggestions(predictionResult.getLabel());
            diagnosisVO.setTreatmentSuggestions(suggestions);

            return diagnosisVO;

        } catch (BusinessException e) {
            // 更新图片状态为诊断失败
            picture.setDiagnosisStatus(3); // 诊断失败
            pictureMapper.updateById(picture);
            throw e;
        } catch (Exception e) {
            log.error("诊断过程异常", e);
            // 更新图片状态为诊断失败
            picture.setDiagnosisStatus(3); // 诊断失败
            pictureMapper.updateById(picture);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "诊断失败：" + e.getMessage());
        }
    }

    /**
     * 获取模型（带缓存）
     */
    private AiModel getModel(Long modelId) {
        String cacheKey = modelId != null && modelId > 0 
                ? CACHE_PREFIX_MODEL + modelId 
                : CACHE_PREFIX_MODEL + "default";
        
        // 1. 先从本地缓存获取
        AiModel cachedModel = LOCAL_MODEL_CACHE.getIfPresent(cacheKey);
        if (cachedModel != null) {
            return cachedModel;
        }
        
        // 2. 本地缓存未命中，从 Redis 获取
        try {
            String jsonValue = stringRedisTemplate.opsForValue().get(cacheKey);
            if (StrUtil.isNotBlank(jsonValue)) {
                AiModel redisModel = JSONUtil.toBean(jsonValue, AiModel.class);
                LOCAL_MODEL_CACHE.put(cacheKey, redisModel);
                return redisModel;
            }
        } catch (Exception e) {
            log.warn("从Redis获取模型缓存失败", e);
        }
        
        // 3. 缓存都未命中，从数据库获取
        AiModel model = null;
        if (modelId != null && modelId > 0) {
            model = aiModelMapper.selectById(modelId);
            if (model == null || model.getStatus() != 1 || model.getIsDelete() != 0) {
                model = null;
            }
        }
        
        // 如果没有指定模型或指定模型不可用，使用默认模型
        if (model == null) {
            LambdaQueryWrapper<AiModel> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AiModel::getIsDefault, 1)
                    .eq(AiModel::getStatus, 1)
                    .eq(AiModel::getIsDelete, 0)
                    .last("LIMIT 1");
            model = aiModelMapper.selectOne(wrapper);
        }
        
        // 4. 缓存模型信息
        if (model != null) {
            LOCAL_MODEL_CACHE.put(cacheKey, model);
            try {
                int expireTime = CACHE_EXPIRE_MODEL + RandomUtil.randomInt(0, 300);
                stringRedisTemplate.opsForValue().set(cacheKey, JSONUtil.toJsonStr(model), expireTime, TimeUnit.SECONDS);
            } catch (Exception e) {
                log.warn("缓存模型信息到Redis失败", e);
            }
        }
        
        return model;
    }

    /**
     * 获取图片文件
     */
    private File getImageFile(Picture picture) {
        String url = picture.getUrl();
        if (StrUtil.isBlank(url)) {
            return null;
        }
        
        File tempFile = null;
        try {
            // 如果是HTTP/HTTPS URL，直接下载
            if (url.startsWith("http://") || url.startsWith("https://")) {
                tempFile = File.createTempFile("diagnosis_", ".jpg");
                cn.hutool.http.HttpUtil.downloadFile(url, tempFile);
                return tempFile;
            }
            
            // 如果是COS路径（包含host前缀），提取key并下载
            // 例如：https://xxx.cos.xxx.com/space/123/image.jpg
            if (url.contains("/")) {
                // 提取路径部分（去掉host）
                String key = url;
                if (url.contains("://")) {
                    // 提取路径部分
                    int pathStart = url.indexOf("/", url.indexOf("://") + 3);
                    if (pathStart > 0) {
                        key = url.substring(pathStart + 1);
                    }
                }
                
                // 从COS下载
                tempFile = File.createTempFile("diagnosis_", ".jpg");
                com.qcloud.cos.model.COSObject cosObject = cosManager.getObject(key);
                try (java.io.InputStream inputStream = cosObject.getObjectContent();
                     java.io.FileOutputStream outputStream = new java.io.FileOutputStream(tempFile)) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                }
                return tempFile;
            }
            
            // 如果是本地路径
            File localFile = new File(url);
            if (localFile.exists()) {
                return localFile;
            }
            
        } catch (Exception e) {
            log.error("获取图片文件失败，url: {}", url, e);
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
            return null;
        }
        
        return null;
    }

    /**
     * 获取中文标签名称
     */
    private String getLabelCn(String label, AiModel model) {
        if (StrUtil.isBlank(label)) {
            return label;
        }
        
        // 优先从 TreatmentSuggestionManager 获取中文标签
        String cnLabel = treatmentSuggestionManager.getLabelCn(label);
        if (cnLabel != null && !cnLabel.equals(label)) {
            return cnLabel;
        }
        
        // 如果没有找到，尝试从模型的class_labels中查找
        if (model != null) {
            String classLabels = model.getClassLabels();
            if (StrUtil.isNotBlank(classLabels)) {
                try {
                    JSONArray labelsArray = JSONUtil.parseArray(classLabels);
                    for (int i = 0; i < labelsArray.size(); i++) {
                        String labelItem = labelsArray.getStr(i);
                        if (labelItem != null && labelItem.contains(label)) {
                            return labelItem;
                        }
                    }
                } catch (Exception e) {
                    log.warn("解析class_labels失败", e);
                }
            }
        }
        
        return label;
    }

    @Override
    public Boolean submitFeedback(Long logId, Integer feedback, String feedbackNote, User loginUser) {
        ThrowUtils.throwIf(logId == null || logId <= 0, ErrorCode.PARAMS_ERROR, "诊断日志ID不能为空");
        ThrowUtils.throwIf(feedback == null || (feedback != 0 && feedback != 1), ErrorCode.PARAMS_ERROR, "反馈值无效");
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NO_AUTH_ERROR);

        DiagnosisLog diagnosisLog = this.getById(logId);
        ThrowUtils.throwIf(diagnosisLog == null, ErrorCode.NOT_FOUND_ERROR, "诊断日志不存在");
        ThrowUtils.throwIf(!diagnosisLog.getUserId().equals(loginUser.getId()), ErrorCode.NO_AUTH_ERROR, "无权操作");

        diagnosisLog.setUserFeedback(feedback);
        diagnosisLog.setFeedbackNote(feedbackNote);
        return this.updateById(diagnosisLog);
    }
}

