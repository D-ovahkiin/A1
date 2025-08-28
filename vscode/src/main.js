// src/main.js

import { createApp } from 'vue'
import App from './App.vue'
import pinia from './stores'

import router from './router/index.js'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ELIcons from '@element-plus/icons-vue'
import  client from "./network/WebSocketclient.js"


const app = createApp(App)
for (let iconName in ELIcons) {
  app.component(iconName, ELIcons[iconName])
}
app.use(router)
app.config.globalProperties.client = client
app.use(ElementPlus)
app.use(pinia)
app.mount('#app')

