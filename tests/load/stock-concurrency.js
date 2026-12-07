import http from "k6/http";
import { check } from "k6";

export const options = {
  scenarios: {
    stock_concurrency: {
      executor: "per-vu-iterations",
      vus: 20,
      iterations: 1,
      maxDuration: "30s",
    },
  },
};

const BASE_URL = "http://localhost:8082";

const PRODUCT_ID = "482f8327-291f-4849-adbe-a6f375b089e9";

export default function () {
  const payload = JSON.stringify({
    type: "exit",
    reason: "sale",
    productId: PRODUCT_ID,
    quantity: 1,
  });

  const params = {
    headers: {
      "Content-Type": "application/json",
      "Authorization": "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJhdXRoLWFwaSIsInN1YiI6Imd1c3Rhdm8udXNlckBtb25hbHkuY29tIiwiZXhwIjoxNzk2Njg3ODcwLCJjb21wYW55SWQiOiIwMmVkYTRlYS03OWJlLTRiZDMtODk2OC03NjUzZWYxZjhhM2QiLCJyb2xlIjoiQURNSU4iLCJpZCI6IjdiNjU1M2E4LWM4NDUtNGViNy04ZjU2LTZkNmVjYjgzYTgxOCJ9.uoQpSOlpnTOG1ER-Ppl50mR7AiK547crlL5g6IqNxh0"
    },
  };

  const response = http.post(`${BASE_URL}/stock-movements/create`, payload, params);

  check(response, {
    "requisição processada": (r) => r.status === 200 || r.status === 201,

    "requisição rejeitada por estoque insuficiente": (r) =>
      r.status === 409 || r.status === 422,
  });
}
