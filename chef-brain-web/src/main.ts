import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import { registerElementIcons } from './plugins/element-icons.ts' // (!!) 1. 导入 Icons 注册函数

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(ElementPlus)
registerElementIcons(app) // (!!) 2. 注册所有 Element Plus Icons

app.mount('#app')
