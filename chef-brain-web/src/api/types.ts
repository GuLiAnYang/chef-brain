/*
 * @Date: 2025-11-08 23:33:23
 * @LastEditors: GuLiAnYang 12519597+guan-zhengxi@user.noreply.gitee.com
 * @LastEditTime: 2025-11-08 23:33:29
 * @FilePath: \chef-brain-web\src\api\types.ts
 */
/**
 * 统一响应封装 (R<T>)
 * 严格遵循《接口文档》 1. 通用约定
 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}
