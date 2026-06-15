import { createApp } from "vue";
import ElementPlus from "element-plus";
import "@/assets/main.scss";
import "element-plus/dist/index.css";
import router from "@/router";
import App from "./App.vue";
import { createPinia } from "pinia";
import { createPersistedState } from "pinia-persistedstate-plugin";

// createApp(App).mount("#app");
const app = createApp(App);
const pinia = createPinia();
const persistedState = createPersistedState();
pinia.use(persistedState);
app.use(pinia);
app.use(router);
app.use(ElementPlus);
app.mount("#app");
