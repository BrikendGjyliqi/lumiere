import './assets/main.css'
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from "pinia"
import { useReveal } from './composables/useReveal.js'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.directive('reveal', useReveal())

app.mount('#app')
