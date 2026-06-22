import http from "./http";
import { cleanQuery } from "../utils/format";

export function fetchAssignments(params) {
  return http.get("/assignments", { params: cleanQuery(params) });
}

export function fetchMyAssignments(params) {
  return http.get("/assignments/mine", { params: cleanQuery(params) });
}
