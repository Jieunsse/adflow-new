import createClient from "openapi-fetch";
import type { paths } from "@adflow/contracts";

// 같은 도메인의 /api/* 로만 호출한다. 개발은 next.config 의 rewrites, 배포는 Pages Function 이 Spring 으로 넘긴다.
export const api = createClient<paths>({ baseUrl: "" });
