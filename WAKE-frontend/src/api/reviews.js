import http from "./http";
import { cleanQuery } from "../utils/format";

export function fetchReviews(params) {
  return http.get("/reviews", { params: cleanQuery(params) });
}

export function createReview(data) {
  return http.post("/reviews", data);
}
