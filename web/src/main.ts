import { createApp } from 'vue'
import { createPinia } from 'pinia'
import 'vant/lib/index.css'
import './style.css'
import App from './App.vue'
import { router } from './router'
import { i18n } from './locales'

createApp(App)
  .use(createPinia())
  .use(router)
  .use(i18n)
  .mount('#app')
