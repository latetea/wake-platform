import http from "./http";
import { cleanQuery } from "../utils/format";

export function fetchAdminStats() {
  return http.get("/admin/stats");
}

export function fetchAdminUsers(params) {
  return http.get("/admin/users", { params: cleanQuery(params) });
}

export function updateUserStatus(id, data) {
  return http.put(`/admin/users/${id}/status`, data);
}

export function fetchAdminTasks(params) {
  return http.get("/admin/tasks", { params: cleanQuery(params) });
}

export function fetchAdminReviews(params) {
  return http.get("/admin/reviews", { params: cleanQuery(params) });
}

export function fetchAdminPayments(params) {
  return http.get("/admin/payments", { params: cleanQuery(params) });
}
