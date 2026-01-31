// @ts-ignore
/* eslint-disable */
import request from '@/request'

export namespace API {
  export interface DiagnosisRequest {
    pictureId?: number
    modelId?: number
    plantType?: string
    spaceId?: number
  }

  export interface DiagnosisVO {
    id?: number
    pictureId?: number
    modelId?: number
    modelName?: string
    resultLabel?: string
    resultLabelCn?: string
    confidence?: number
    processingTime?: number
    createTime?: string
    treatmentSuggestions?: DiagnosisVO.TreatmentSuggestion[]
    userFeedback?: number
    feedbackNote?: string
  }

  export namespace DiagnosisVO {
    export interface TreatmentSuggestion {
      type?: string
      title?: string
      content?: string
      priority?: number
    }
  }

  export interface BaseResponseDiagnosisVO {
    code?: number
    data?: DiagnosisVO
    message?: string
  }

  export interface BaseResponseBoolean {
    code?: number
    data?: boolean
    message?: string
  }
}

/**
 * 上传图片并诊断
 */
export async function diagnoseByUploadUsingPost(
  body: {},
  file?: File,
  modelId?: number,
  plantType?: string,
  options?: { [key: string]: any },
) {
  const formData = new FormData()
  if (file) {
    formData.append('file', file)
  }
  if (modelId !== undefined) {
    formData.append('modelId', String(modelId))
  }
  if (plantType !== undefined) {
    formData.append('plantType', String(plantType))
  }

  return request<API.BaseResponseDiagnosisVO>('/api/diagnosis/upload', {
    method: 'POST',
    data: formData,
    requestType: 'form',
    ...(options || {}),
  })
}

/**
 * 诊断已上传的图片
 */
export async function diagnoseByPictureIdUsingPost(
  body: API.DiagnosisRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseDiagnosisVO>('/api/diagnosis/picture', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/**
 * 提交用户反馈
 */
export async function submitFeedbackUsingPost(
  logId: number,
  feedback: number,
  feedbackNote?: string,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean>('/api/diagnosis/feedback', {
    method: 'POST',
    params: {
      logId,
      feedback,
      feedbackNote,
    },
    ...(options || {}),
  })
}

