import http from "./http";

export function login(data) {
  return http.post("/auth/login", data);
}

export function register(data) {
  return http.post("/auth/register", data);
}

export function logout() {
  return http.post("/auth/logout");
}

export function fetchMe() {
  return http.get("/auth/me");
}

export function updateMe(data) {
  return http.put("/auth/me", data);
}

export function changePassword(data) {
  return http.put("/auth/password", data);
}

export function sendResetCode(data) {
  return http.post("/auth/password-reset/code", data);
}

export function resetPassword(data) {
  return http.post("/auth/password-reset", data);
}
