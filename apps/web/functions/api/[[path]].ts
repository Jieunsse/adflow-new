// Cloudflare Pages Function. 브라우저가 같은 도메인으로 보낸 /api/* 요청을 OCI 의 Spring 으로 넘긴다.
// 같은 도메인이라 로그인 쿠키가 다른 도메인 쿠키로 막히지 않는다. API_ORIGIN 은 Pages 환경변수로 준다.
type Context = { request: Request; env: { API_ORIGIN: string } };

export const onRequest = async ({ request, env }: Context) => {
  const url = new URL(request.url);
  const target = new URL(url.pathname + url.search, env.API_ORIGIN);
  return fetch(new Request(target, request), { redirect: "manual" });
};
