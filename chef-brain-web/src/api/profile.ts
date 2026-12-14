import request from '@/utils/request'
import type { ApiResponse } from '@/api/types'

/**
 * 接口文档 3.1 & 3.2 的数据 DTO
 */
export interface ProfileData {
  taboos: string[]
  tastes: string[]
  healthGoal: string
}

/**
 * 3.1 获取用户偏好
 * 接口文档: GET /api/v1/profiles/preferences
 */
export const getProfileApi = () => {
  return request({
    url: '/profiles/preferences',
    method: 'get'
  }) as Promise<ApiResponse<ProfileData>>
}

/**
 * 3.2 更新用户偏好
 * 接口文档: PUT /api/v1/profiles/preferences
 * @param data - ProfileData
 */
export const updateProfileApi = (data: ProfileData) => {
  return request({
    url: '/profiles/preferences',
    method: 'put',
    data
  }) as Promise<ApiResponse<null>> // data 为 null
}
