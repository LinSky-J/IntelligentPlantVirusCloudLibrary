// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** 获取可用模型列表 GET /api/ai-model/list/available */
export async function listAvailableModelsUsingGet(options?: { [key: string]: any }) {
  return request<API.BaseResponseListAiModelVO_>('/api/ai-model/list/available', {
    method: 'GET',
    ...(options || {}),
  })
}

/** 获取默认模型 GET /api/ai-model/default */
export async function getDefaultModelUsingGet(options?: { [key: string]: any }) {
  return request<API.BaseResponseAiModelVO_>('/api/ai-model/default', {
    method: 'GET',
    ...(options || {}),
  })
}

/** 根据ID获取模型信息 GET /api/ai-model/get/vo */
export async function getModelVOByIdUsingGet(
  params: { id: number },
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseAiModelVO_>('/api/ai-model/get/vo', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 添加模型（管理员） POST /api/ai-model/add */
export async function addModelUsingPost(
  body: API.AiModelAddRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseLong_>('/api/ai-model/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** 更新模型（管理员） POST /api/ai-model/update */
export async function updateModelUsingPost(
  body: API.AiModelUpdateRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/ai-model/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** 删除模型（管理员） POST /api/ai-model/delete */
export async function deleteModelUsingPost(
  body: API.DeleteRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/ai-model/delete', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** 设置默认模型（管理员） POST /api/ai-model/set-default */
export async function setDefaultModelUsingPost(
  params: { modelId: number },
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/ai-model/set-default', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 启用/禁用模型（管理员） POST /api/ai-model/update-status */
export async function updateModelStatusUsingPost(
  params: { modelId: number; status: number },
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/ai-model/update-status', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 分页查询模型列表（管理员） POST /api/ai-model/list/page */
export async function listModelByPageUsingPost(
  body: API.AiModelQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageAiModel_>('/api/ai-model/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}






