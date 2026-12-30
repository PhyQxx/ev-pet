import App from './App.vue'
import { createSSRApp } from 'vue'

/** UniApp Vue 3 的统一应用入口；业务路由仍由 pages.json 管理。 */
export function createApp() {
  const app = createSSRApp(App)
  return { app }
}
