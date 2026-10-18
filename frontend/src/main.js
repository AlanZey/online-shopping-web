import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
// 如果你有style.css就保留，没有就删掉这行
//import './style.css' 

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.mount('#app')