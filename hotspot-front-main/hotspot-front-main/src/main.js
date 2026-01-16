import 'vue-toastification/dist/index.css';
import Toast, { POSITION } from "vue-toastification"; // Import Toast and POSITION
import './assets/tailwind.css';
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router/index.js'
// import  {store} from './store';  // Import the store


const app = createApp(App)
const pinia = createPinia();
// app.use(store); // Make sure to use the store here

app.use(createPinia())
app.use(router)
app.use(Toast, {
    position: POSITION.TOP_RIGHT,
    timeout: 3000, // Toast stays for 3 seconds
  });

app.mount('#app')
