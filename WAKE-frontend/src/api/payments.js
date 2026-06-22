import http from "./http";
import { cleanQuery } from "../utils/format";

export function fetchPayments(params) {
  return http.get("/payments", { params: cleanQuery(params) });
}

export function fetchPaymentDetail(id) {
  return http.get(`/payments/${id}`);
}

export function createPaymentOrder(taskId) {
  return http.post(`/payments/tasks/${taskId}`);
}

export function syncPayment(id) {
  return http.post(`/payments/${id}/sync`);
}

export function refundPayment(id, reason) {
  return http.post(`/payments/${id}/refund`, null, { params: cleanQuery({ reason }) });
}
