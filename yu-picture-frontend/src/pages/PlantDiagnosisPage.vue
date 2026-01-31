<template>
  <div id="plantDiagnosisPage">
    <!-- 页面头部 -->
    <div class="page-header animate-fade-in-down">
      <div class="header-content">
        <div class="header-icon">
          <ExperimentOutlined />
        </div>
        <div class="header-text">
          <h1 class="page-title">智能植物病害诊断</h1>
          <p class="page-desc">上传植物叶片图片，AI将自动识别病害类型并提供专业防治建议</p>
        </div>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="main-content">
      <a-row :gutter="24">
        <!-- 左侧上传区域 -->
        <a-col :xs="24" :lg="10">
          <div class="upload-card animate-fade-in-left">
            <div class="card-header">
              <CloudUploadOutlined class="card-icon" />
              <span>上传图片</span>
            </div>
            
            <!-- 上传区域 -->
            <div class="upload-area" :class="{ 'has-image': fileList && fileList.length > 0 }">
              <a-upload
                v-model:file-list="fileList"
                name="file"
                list-type="picture-card"
                :show-upload-list="true"
                :before-upload="beforeUpload"
                :custom-request="handleUpload"
                :disabled="diagnosing"
                accept="image/*"
                class="custom-upload"
              >
                <div v-if="!fileList || fileList.length === 0" class="upload-placeholder">
                  <div class="upload-icon-wrapper">
                    <PlusOutlined class="upload-icon" />
                  </div>
                  <p class="upload-text">点击或拖拽上传</p>
                  <p class="upload-hint">支持 JPG、PNG、WEBP 格式</p>
                </div>
              </a-upload>
            </div>

            <!-- 选项配置 -->
            <div class="options-section">
              <!-- 模型选择 -->
              <div class="option-item">
                <label class="option-label">
                  <RobotOutlined />
                  选择AI模型
                </label>
                <a-select
                  v-model:value="selectedModelId"
                  placeholder="请选择模型（默认使用推荐模型）"
                  style="width: 100%"
                  :loading="loadingModels"
                  allow-clear
                  size="large"
                  :disabled="loadingModels || modelList.length === 0"
                >
                  <a-select-option
                    v-for="model in modelList"
                    :key="model.id"
                    :value="model.id"
                  >
                    <div class="model-option">
                      <span class="model-name">{{ model.modelName }}</span>
                      <a-tag v-if="model.isDefault === 1" color="green" size="small">推荐</a-tag>
                      <a-tag color="blue" size="small">v{{ model.modelVersion }}</a-tag>
                    </div>
                  </a-select-option>
                </a-select>
                <div v-if="selectedModel" class="option-hint">
                  <span class="hint-label">模型说明：</span>
                  {{ selectedModel.description || '暂无描述' }}
                  <span v-if="selectedModel.modelPath" class="hint-path">
                    （{{ selectedModel.modelPath }}）
                  </span>
                </div>
                <div v-else-if="modelList.length > 0" class="option-hint">
                  <span class="hint-label">当前使用：</span>
                  {{ modelList.find(m => m.isDefault === 1)?.modelName || '默认模型' }}
                </div>
                <div v-if="modelList.length === 0 && !loadingModels" class="option-hint error">
                  未找到可用模型，请联系管理员
                </div>
              </div>

              <!-- 植物类型 -->
              <div class="option-item">
                <label class="option-label">
                  <BranchesOutlined />
                  植物类型（可选）
                </label>
                <a-select
                  v-model:value="plantType"
                  placeholder="请选择植物类型"
                  style="width: 100%"
                  allow-clear
                  size="large"
                >
                  <a-select-option value="番茄">🍅 番茄</a-select-option>
                  <a-select-option value="苹果">🍎 苹果</a-select-option>
                  <a-select-option value="玉米">🌽 玉米</a-select-option>
                  <a-select-option value="葡萄">🍇 葡萄</a-select-option>
                  <a-select-option value="马铃薯">🥔 马铃薯</a-select-option>
                  <a-select-option value="草莓">🍓 草莓</a-select-option>
                  <a-select-option value="桃">🍑 桃</a-select-option>
                  <a-select-option value="樱桃">🍒 樱桃</a-select-option>
                  <a-select-option value="甜椒">🫑 甜椒</a-select-option>
                  <a-select-option value="南瓜">🎃 南瓜</a-select-option>
                  <a-select-option value="柑橘">🍊 柑橘</a-select-option>
                </a-select>
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="action-buttons">
              <a-button
                type="primary"
                size="large"
                block
                :loading="diagnosing"
                :disabled="!fileList || fileList.length === 0"
                class="diagnose-btn"
                @click="handleDiagnose"
              >
                <template #icon>
                  <ThunderboltOutlined v-if="!diagnosing" />
                  <LoadingOutlined v-else />
                </template>
                {{ diagnosing ? '正在分析中...' : '开始智能诊断' }}
              </a-button>
              <a-button
                size="large"
                block
                :disabled="diagnosing"
                class="reset-btn"
                @click="handleReset"
              >
                <ReloadOutlined />
                重置
              </a-button>
            </div>
          </div>
        </a-col>

        <!-- 右侧结果区域 -->
        <a-col :xs="24" :lg="14">
          <!-- 诊断中动画 -->
          <div v-if="diagnosing" class="analyzing-card animate-fade-in">
            <div class="analyzing-content">
              <div class="analyzing-spinner">
                <div class="spinner-ring"></div>
                <div class="spinner-ring"></div>
                <div class="spinner-ring"></div>
                <ExperimentOutlined class="spinner-icon" />
              </div>
              <h3 class="analyzing-title">AI正在分析中...</h3>
              <p class="analyzing-desc">正在识别植物叶片病害特征</p>
            </div>
          </div>

          <!-- 诊断结果 -->
          <div v-else-if="diagnosisResult" class="result-card animate-fade-in-right">
            <!-- 结果概览 -->
            <div class="result-header" :class="getResultClass(diagnosisResult.resultLabel)">
              <div class="result-badge">
                <CheckCircleOutlined v-if="isHealthy(diagnosisResult.resultLabel)" />
                <WarningOutlined v-else />
              </div>
              <div class="result-main">
                <div class="result-label">{{ diagnosisResult.resultLabelCn || diagnosisResult.resultLabel }}</div>
                <div class="result-meta">
                  <span class="confidence-badge" :class="getConfidenceClass(diagnosisResult.confidence)">
                    置信度 {{ (diagnosisResult.confidence * 100).toFixed(1) }}%
                  </span>
                  <span class="time-badge">
                    <ClockCircleOutlined />
                    {{ diagnosisResult.processingTime }}ms
                  </span>
                </div>
              </div>
            </div>

            <!-- 模型信息 -->
            <div class="model-info-bar">
              <RobotOutlined />
              使用模型：{{ diagnosisResult.modelName }}
            </div>

            <!-- 防治建议 -->
            <div v-if="diagnosisResult.treatmentSuggestions?.length" class="treatment-section">
              <h3 class="section-title">
                <MedicineBoxOutlined />
                防治建议
              </h3>
              <div class="treatment-list">
                <div 
                  v-for="(item, index) in diagnosisResult.treatmentSuggestions" 
                  :key="index"
                  class="treatment-item"
                  :class="'type-' + item.type"
                >
                  <div class="treatment-header">
                    <a-tag :color="getTagColor(item.type)" class="type-tag">
                      {{ getTypeName(item.type) }}
                    </a-tag>
                    <span class="treatment-title">{{ item.title }}</span>
                    <a-tag v-if="item.priority === 1" color="red" class="priority-tag">
                      高优先级
                    </a-tag>
                  </div>
                  <div class="treatment-content">{{ item.content }}</div>
                </div>
              </div>
            </div>

            <!-- 用户反馈 -->
            <div class="feedback-section">
              <h3 class="section-title">
                <CommentOutlined />
                诊断反馈
              </h3>
              <div class="feedback-actions">
                <a-button
                  :type="userFeedback === 1 ? 'primary' : 'default'"
                  size="large"
                  class="feedback-btn accurate"
                  :class="{ active: userFeedback === 1 }"
                  @click="handleFeedback(1)"
                >
                  <LikeOutlined />
                  准确
                </a-button>
                <a-button
                  :type="userFeedback === 0 ? 'primary' : 'default'"
                  size="large"
                  danger
                  class="feedback-btn inaccurate"
                  :class="{ active: userFeedback === 0 }"
                  @click="handleFeedback(0)"
                >
                  <DislikeOutlined />
                  不准确
                </a-button>
              </div>
              
              <div v-if="userFeedback !== null" class="feedback-note animate-fade-in">
                <a-textarea
                  v-model:value="feedbackNote"
                  placeholder="请输入反馈备注（可选）"
                  :rows="3"
                  class="feedback-textarea"
                />
                <a-button
                  type="primary"
                  :loading="submittingFeedback"
                  class="submit-feedback-btn"
                  @click="submitFeedback"
                >
                  <SendOutlined />
                  提交反馈
                </a-button>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-else class="empty-card animate-fade-in">
            <div class="empty-content">
              <div class="empty-icon-wrapper">
                <CameraOutlined class="empty-icon" />
              </div>
              <h3 class="empty-title">等待上传图片</h3>
              <p class="empty-desc">上传植物叶片图片后，AI将自动进行病害分析</p>
              <div class="feature-list">
                <div class="feature-item">
                  <CheckCircleOutlined />
                  <span>支持38种常见病害识别</span>
                </div>
                <div class="feature-item">
                  <CheckCircleOutlined />
                  <span>毫秒级诊断速度</span>
                </div>
                <div class="feature-item">
                  <CheckCircleOutlined />
                  <span>专业防治建议</span>
                </div>
              </div>
            </div>
          </div>
        </a-col>
      </a-row>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue'
import {
  ExperimentOutlined,
  PlusOutlined,
  CloudUploadOutlined,
  RobotOutlined,
  BranchesOutlined,
  ThunderboltOutlined,
  LoadingOutlined,
  ReloadOutlined,
  CheckCircleOutlined,
  WarningOutlined,
  ClockCircleOutlined,
  MedicineBoxOutlined,
  CommentOutlined,
  LikeOutlined,
  DislikeOutlined,
  SendOutlined,
  CameraOutlined,
} from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'
import type { UploadProps } from 'ant-design-vue'
import { diagnoseByUploadUsingPost, submitFeedbackUsingPost } from '@/api/diagnosisController.ts'
import { listAvailableModelsUsingGet } from '@/api/aiModelController.ts'

// 表单数据
const fileList = ref<UploadProps['fileList']>([])
const plantType = ref<string>()
const selectedModelId = ref<number>()
const diagnosing = ref(false)
const diagnosisResult = ref<API.DiagnosisVO>()

// 模型列表
const modelList = ref<API.AiModelVO[]>([])
const loadingModels = ref(false)

// 反馈
const userFeedback = ref<number | null>(null)
const feedbackNote = ref<string>('')
const submittingFeedback = ref(false)

const selectedModel = computed(() => {
  if (!selectedModelId.value) {
    return modelList.value.find(m => m.isDefault === 1)
  }
  return modelList.value.find(m => m.id === selectedModelId.value)
})

const loadModels = async () => {
  loadingModels.value = true
  try {
    const res = await listAvailableModelsUsingGet()
    if (res.data.code === 0 && res.data.data) {
      modelList.value = res.data.data
    }
  } catch (error) {
    console.error('加载模型列表失败', error)
  } finally {
    loadingModels.value = false
  }
}

onMounted(() => {
  loadModels()
})

const beforeUpload: UploadProps['beforeUpload'] = (file) => {
  const isImage = file.type?.startsWith('image/')
  if (!isImage) {
    message.error('只能上传图片文件！')
    return false
  }
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    message.error('图片大小不能超过 2MB！')
    return false
  }
  return false
}

const handleUpload: UploadProps['customRequest'] = ({ file }) => {
  fileList.value = [file as any]
}

const handleDiagnose = async () => {
  if (!fileList.value || fileList.value.length === 0) {
    message.warning('请先上传图片')
    return
  }

  diagnosing.value = true
  diagnosisResult.value = undefined
  userFeedback.value = null
  feedbackNote.value = ''

  try {
    const file = fileList.value[0].originFileObj || fileList.value[0]
    const res = await diagnoseByUploadUsingPost(
      { modelId: selectedModelId.value },
      file,
      selectedModelId.value,
      plantType.value
    )
    
    if (res.data.code === 0 && res.data.data) {
      diagnosisResult.value = res.data.data
      message.success('诊断完成！')
    } else {
      message.error('诊断失败：' + res.data.message)
    }
  } catch (error: any) {
    console.error('诊断失败', error)
    message.error('诊断失败：' + (error.message || '网络错误'))
  } finally {
    diagnosing.value = false
  }
}

const handleReset = () => {
  fileList.value = []
  diagnosisResult.value = undefined
  userFeedback.value = null
  feedbackNote.value = ''
}

const isHealthy = (label: string) => {
  return label?.toLowerCase().includes('healthy')
}

const getResultClass = (label: string) => {
  return isHealthy(label) ? 'healthy' : 'diseased'
}

const getConfidenceClass = (confidence: number) => {
  if (confidence >= 0.9) return 'high'
  if (confidence >= 0.7) return 'medium'
  return 'low'
}

const handleFeedback = (feedback: number) => {
  userFeedback.value = feedback
}

const submitFeedback = async () => {
  if (userFeedback.value === null || !diagnosisResult.value?.id) {
    return
  }

  submittingFeedback.value = true
  try {
    const res = await submitFeedbackUsingPost(
      diagnosisResult.value.id,
      userFeedback.value,
      feedbackNote.value
    )
    
    if (res.data.code === 0) {
      message.success('感谢您的反馈！')
      userFeedback.value = null
      feedbackNote.value = ''
    } else {
      message.error('反馈提交失败：' + res.data.message)
    }
  } catch (error: any) {
    message.error('反馈提交失败：' + (error.message || '网络错误'))
  } finally {
    submittingFeedback.value = false
  }
}

const getTagColor = (type: string) => {
  const colorMap: Record<string, string> = {
    prevention: 'blue',
    treatment: 'red',
    management: 'green',
  }
  return colorMap[type] || 'default'
}

const getTypeName = (type: string) => {
  const nameMap: Record<string, string> = {
    prevention: '预防',
    treatment: '治疗',
    management: '管理',
  }
  return nameMap[type] || type
}
</script>

<style scoped>
#plantDiagnosisPage {
  padding: 0;
}

/* 页面头部 */
.page-header {
  background: linear-gradient(135deg, #064e3b 0%, #065f46 50%, #047857 100%);
  border-radius: var(--radius-xl);
  padding: 40px;
  margin-bottom: 24px;
  position: relative;
  overflow: hidden;
}

.page-header::before {
  content: '';
  position: absolute;
  inset: 0;
  background: radial-gradient(circle at 80% 20%, rgba(52, 211, 153, 0.2) 0%, transparent 50%);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 20px;
  position: relative;
  z-index: 1;
}

.header-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 72px;
  height: 72px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 20px;
  font-size: 32px;
  color: white;
  backdrop-filter: blur(10px);
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  color: white;
  margin: 0 0 8px 0;
}

.page-desc {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0;
}

/* 卡片通用样式 */
.upload-card,
.result-card,
.empty-card,
.analyzing-card {
  background: white;
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-md);
  overflow: hidden;
}

/* 上传卡片 */
.upload-card {
  padding: 24px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 20px;
}

.card-icon {
  color: var(--primary-color);
}

.upload-area {
  margin-bottom: 24px;
}

.custom-upload :deep(.ant-upload-select) {
  width: 100% !important;
  height: 200px !important;
  border-radius: var(--radius-lg) !important;
  border: 2px dashed var(--border-color) !important;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%) !important;
  transition: all var(--duration-normal) ease !important;
}

.custom-upload :deep(.ant-upload-select:hover) {
  border-color: var(--primary-color) !important;
  background: linear-gradient(135deg, #f0fdf4 0%, #ecfeff 100%) !important;
}

.upload-placeholder {
  text-align: center;
  padding: 20px;
}

.upload-icon-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  background: var(--primary-gradient);
  border-radius: 50%;
  margin-bottom: 16px;
  animation: float 3s ease-in-out infinite;
}

.upload-icon {
  font-size: 28px;
  color: white;
}

.upload-text {
  font-size: 16px;
  font-weight: 500;
  color: var(--text-primary);
  margin: 0 0 4px 0;
}

.upload-hint {
  font-size: 13px;
  color: var(--text-muted);
  margin: 0;
}

.has-image .custom-upload :deep(.ant-upload-list-item) {
  width: 100% !important;
  height: 200px !important;
  border-radius: var(--radius-lg) !important;
}

/* 选项配置 */
.options-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-bottom: 24px;
}

.option-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.option-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
}

.option-hint {
  font-size: 12px;
  color: var(--text-muted);
  padding-left: 4px;
  margin-top: 6px;
  line-height: 1.5;
}

.option-hint.error {
  color: var(--error-color);
}

.hint-label {
  font-weight: 500;
  color: var(--text-secondary);
}

.hint-path {
  color: var(--text-muted);
  font-size: 11px;
}

.model-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.model-name {
  flex: 1;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.diagnose-btn {
  height: 52px;
  font-size: 16px;
  font-weight: 600;
  border-radius: var(--radius-md) !important;
  background: var(--primary-gradient) !important;
  box-shadow: 0 4px 16px rgba(16, 185, 129, 0.35) !important;
}

.diagnose-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(16, 185, 129, 0.45) !important;
}

.reset-btn {
  height: 44px;
  border-radius: var(--radius-md) !important;
}

/* 分析中动画 */
.analyzing-card {
  padding: 80px 40px;
  text-align: center;
}

.analyzing-spinner {
  position: relative;
  width: 120px;
  height: 120px;
  margin: 0 auto 24px;
}

.spinner-ring {
  position: absolute;
  inset: 0;
  border: 3px solid transparent;
  border-radius: 50%;
}

.spinner-ring:nth-child(1) {
  border-top-color: var(--primary-color);
  animation: spin 1s linear infinite;
}

.spinner-ring:nth-child(2) {
  inset: 10px;
  border-right-color: var(--primary-light);
  animation: spin 1.5s linear infinite reverse;
}

.spinner-ring:nth-child(3) {
  inset: 20px;
  border-bottom-color: var(--secondary-color);
  animation: spin 2s linear infinite;
}

.spinner-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 32px;
  color: var(--primary-color);
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.analyzing-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
}

.analyzing-desc {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

/* 结果卡片 */
.result-card {
  overflow: visible;
}

.result-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  border-radius: var(--radius-xl) var(--radius-xl) 0 0;
}

.result-header.healthy {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
}

.result-header.diseased {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
}

.result-badge {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  font-size: 28px;
}

.result-header.healthy .result-badge {
  background: var(--success-color);
  color: white;
}

.result-header.diseased .result-badge {
  background: var(--warning-color);
  color: white;
}

.result-main {
  flex: 1;
}

.result-label {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.result-meta {
  display: flex;
  gap: 12px;
}

.confidence-badge,
.time-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}

.confidence-badge {
  background: white;
}

.confidence-badge.high { color: var(--success-color); }
.confidence-badge.medium { color: var(--warning-color); }
.confidence-badge.low { color: var(--error-color); }

.time-badge {
  background: rgba(0, 0, 0, 0.05);
  color: var(--text-secondary);
}

.model-info-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: var(--bg-secondary);
  font-size: 13px;
  color: var(--text-secondary);
}

/* 防治建议 */
.treatment-section,
.feedback-section {
  padding: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 16px 0;
}

.treatment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.treatment-item {
  padding: 16px;
  border-radius: var(--radius-md);
  background: var(--bg-secondary);
  border-left: 4px solid;
}

.treatment-item.type-prevention { border-left-color: #3b82f6; }
.treatment-item.type-treatment { border-left-color: #ef4444; }
.treatment-item.type-management { border-left-color: #22c55e; }

.treatment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.treatment-title {
  font-weight: 600;
  color: var(--text-primary);
}

.treatment-content {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.7;
  white-space: pre-line;
}

/* 反馈区域 */
.feedback-section {
  border-top: 1px solid var(--border-color);
}

.feedback-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.feedback-btn {
  flex: 1;
  height: 44px;
  border-radius: var(--radius-md) !important;
}

.feedback-note {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.feedback-textarea {
  border-radius: var(--radius-md) !important;
}

.submit-feedback-btn {
  align-self: flex-end;
}

/* 空状态 */
.empty-card {
  padding: 60px 40px;
  text-align: center;
}

.empty-icon-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, var(--bg-secondary) 0%, var(--border-color) 100%);
  border-radius: 50%;
  margin-bottom: 24px;
}

.empty-icon {
  font-size: 48px;
  color: var(--text-muted);
}

.empty-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px 0;
}

.empty-desc {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0 0 32px 0;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-width: 280px;
  margin: 0 auto;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  background: var(--bg-secondary);
  border-radius: var(--radius-md);
  font-size: 14px;
  color: var(--text-secondary);
}

.feature-item :deep(.anticon) {
  color: var(--primary-color);
}
</style>
