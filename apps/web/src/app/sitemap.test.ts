import { expect, test } from "vitest";
import sitemap from "./sitemap";

test("사이트맵에는 공개 페이지만 들어가고 /app 아래 화면은 들어가지 않는다", () => {
  const urls = sitemap().map((entry) => new URL(entry.url).pathname);

  expect(urls).toContain("/");
  expect(urls.filter((path) => path.startsWith("/app"))).toEqual([]);
});
