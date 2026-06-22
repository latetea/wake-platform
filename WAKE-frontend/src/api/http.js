import axios from "axios";
import router from "../router";
import store from "../store";
import { showErrorPopup } from "../utils/errorNotifier";
import { clearToken, clearUser, getToken } from "../utils/storage";

const service = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || "/api",
  timeout: 15000
});

service.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = token;
  }
  return config;
});

service.interceptors.response.use(
  (response) => {
    const payload = response.data;
    if (payload && Object.prototype.hasOwnProperty.call(payload, "code")) {
      if (payload.code === 200 || payload.code === 0) {
        return payload.data;
      }
      showErrorPopup(payload.message || "请求失败");
      return Promise.reject(payload);
    }
    return payload;
  },
  (error) => {
    const status = error.response && error.response.status;
    const message =
      (error.response && error.response.data && error.response.data.message) ||
      error.message ||
      "网络异常";
    if (status === 401) {
      clearToken();
      clearUser();
      store.commit("session/clearSession");
      if (router.currentRoute.path !== "/auth") {
        router.replace({ path: "/auth", query: { redirect: router.currentRoute.fullPath } });
      }
    }
    showErrorPopup(message);
    return Promise.reject(error);
  }
);

export default service;
