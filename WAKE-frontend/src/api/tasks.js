import http from "./http";
import { cleanQuery } from "../utils/format";

export function fetchTaskList(params) {
  return http.get("/tasks", { params: cleanQuery(params) });
}

export function fetchTaskDetail(id) {
  return http.get(`/tasks/${id}`);
}

export function createTask(data) {
  return http.post("/tasks", data);
}

export function updateTask(id, data) {
  return http.put(`/tasks/${id}`, data);
}

export function acceptTask(id) {
  return http.post(`/tasks/${id}/accept`);
}

export function deliverTask(id, data) {
  return http.post(`/tasks/${id}/deliver`, data);
}

export function confirmDelivery(id) {
  return http.post(`/tasks/${id}/confirm-delivery`);
}

export function rejectDelivery(id, data) {
  return http.post(`/tasks/${id}/reject-delivery`, data);
}

export function closeTask(id, data) {
  return http.post(`/tasks/${id}/close`, data);
}

export function fetchMyEmployerTasks(params) {
  return http.get("/tasks/mine/employer", { params: cleanQuery(params) });
}

export function fetchMyFreelancerTasks(params) {
  return http.get("/tasks/mine/freelancer", { params: cleanQuery(params) });
}
