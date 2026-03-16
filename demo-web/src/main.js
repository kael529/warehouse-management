import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'
import App from './App.vue'
import './assets/global.css'
import axios from "axios";
import router from './router'
import store from "./store";

const app = createApp(App)  // 只创建一次

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component)
}

// 忽略 ResizeObserver 错误
const ignoreError = (e) => {
    if (e.message.includes('ResizeObserver loop completed with undelivered notifications')) {
        e.stopImmediatePropagation()
    }
}
window.addEventListener('error', ignoreError, true)

app.use(ElementPlus)
app.config.globalProperties.$axios = axios
app.use(router)
app.use(store)
app.mount('#app')  // 只挂载一次，注意这里直接写 '#app'，不用对象