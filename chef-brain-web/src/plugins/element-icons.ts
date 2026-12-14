/*
 * @Date: 2025-11-08 23:43:11
 * @LastEditors: GuLiAnYang 12519597+guan-zhengxi@user.noreply.gitee.com
 * @LastEditTime: 2025-11-08 23:43:16
 * @FilePath: \chef-brain-web\src\plugins\element-icon.ts
 */
// src/plugins/element-icons.ts
import type { App } from 'vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

export function registerElementIcons(app: App): void {
  for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
  }
}
