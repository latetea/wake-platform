import Vue from "vue";
import ElementUI from "element-ui";
import "element-ui/lib/theme-chalk/index.css";
import App from "./App.vue";
import router from "./router";
import store from "./store";
import "./styles/global.css";
import { bootstrapSession } from "./store/session";
import { showErrorPopup } from "./utils/errorNotifier";

Vue.config.productionTip = false;
Vue.use(ElementUI);

Vue.config.errorHandler = (error) => {
  console.error(error);
  showErrorPopup(error && error.message ? error.message : "页面运行异常，请稍后重试");
};

window.addEventListener("error", (event) => {
  const message =
    (event.error && event.error.message) || event.message || "页面运行异常，请稍后重试";
  showErrorPopup(message);
});

window.addEventListener("unhandledrejection", (event) => {
  const reason = event.reason;
  const message =
    (reason && reason.message) ||
    (typeof reason === "string" ? reason : "") ||
    "页面运行异常，请稍后重试";
  showErrorPopup(message);
});

bootstrapSession(store);

new Vue({
  router,
  store,
  render: (h) => h(App)
}).$mount("#app");
