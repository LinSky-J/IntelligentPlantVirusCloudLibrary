package com.yupi.yupicturebackend.manager.pytorch;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.yupi.yupicturebackend.exception.BusinessException;
import com.yupi.yupicturebackend.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * PyTorch模型推理管理器
 * 支持两种方式：
 * 1. 通过Python服务调用（推荐）
 * 2. 直接调用本地模型（需要配置）
 */
@Slf4j
@Component
public class PyTorchModelManager {

    /**
     * Python服务地址（如果使用Python服务方式）
     */
    @Value("${pytorch.service.url:http://localhost:5000}")
    private String pythonServiceUrl;

    /**
     * 是否使用Python服务（true-使用Python服务，false-直接调用模型）
     */
    @Value("${pytorch.service.enabled:true}")
    private Boolean usePythonService;

    /**
     * 模型文件基础路径
     */
    @Value("${pytorch.model.basePath:./local_models}")
    private String modelBasePath;

    /**
     * 执行模型推理
     *
     * @param imageFile 图片文件
     * @param modelPath 模型路径（相对于modelBasePath）
     * @return 推理结果
     */
    public ModelPredictionResult predict(File imageFile, String modelPath) {
        if (usePythonService) {
            return predictByPythonService(imageFile, modelPath);
        } else {
            // 直接调用模型（需要集成DeepJavaLibrary等）
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "直接调用模型功能暂未实现，请使用Python服务方式");
        }
    }

    /**
     * 通过Python服务进行推理
     *
     * @param imageFile 图片文件
     * @param modelPath 模型路径
     * @return 推理结果
     */
    private ModelPredictionResult predictByPythonService(File imageFile, String modelPath) {
        try {
            // 构建请求URL
            String url = pythonServiceUrl + "/predict";
            
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("model_path", modelPath);

            // 发送POST请求，上传图片文件
            HttpResponse response = HttpRequest.post(url)
                    .form("file", imageFile)
                    .form("model_path", modelPath)
                    .timeout(30000) // 30秒超时
                    .execute();

            if (!response.isOk()) {
                log.error("Python服务调用失败，状态码：{}，响应：{}", response.getStatus(), response.body());
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "模型推理服务调用失败");
            }

            // 解析响应
            String body = response.body();
            JSONObject jsonObject = JSONUtil.parseObj(body);

            if (!jsonObject.getBool("success", false)) {
                String errorMsg = jsonObject.getStr("error", "推理失败");
                log.error("模型推理失败：{}", errorMsg);
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "模型推理失败：" + errorMsg);
            }

            // 解析结果
            JSONObject result = jsonObject.getJSONObject("result");
            ModelPredictionResult predictionResult = new ModelPredictionResult();
            predictionResult.setLabel(result.getStr("label"));
            predictionResult.setConfidence(result.getBigDecimal("confidence"));
            predictionResult.setProcessingTime(result.getInt("processing_time", 0));
            predictionResult.setAllProbabilities(result.getJSONObject("all_probabilities"));

            return predictionResult;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用Python服务异常", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "模型推理服务异常：" + e.getMessage());
        }
    }

    /**
     * 获取模型完整路径
     *
     * @param modelPath 模型相对路径
     * @return 完整路径
     */
    public String getModelFullPath(String modelPath) {
        if (StrUtil.isBlank(modelPath)) {
            return null;
        }
        if (FileUtil.isAbsolutePath(modelPath)) {
            return modelPath;
        }
        return FileUtil.normalize(modelBasePath + "/" + modelPath);
    }

    /**
     * 模型预测结果
     */
    @lombok.Data
    public static class ModelPredictionResult {
        /**
         * 预测标签
         */
        private String label;

        /**
         * 置信度
         */
        private java.math.BigDecimal confidence;

        /**
         * 处理耗时（毫秒）
         */
        private Integer processingTime;

        /**
         * 所有类别的概率（JSON格式）
         */
        private JSONObject allProbabilities;
    }
}








