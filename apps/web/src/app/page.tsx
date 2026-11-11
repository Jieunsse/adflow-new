"use client";

import { useQuery } from "@tanstack/react-query";

// 스캐폴딩 확인용 첫 화면. 웹 → /api 프록시 → Spring 연결이 살아 있는지만 보여준다.
export default function Home() {
  const health = useQuery({
    queryKey: ["health"],
    queryFn: async () => {
      const res = await fetch("/api/actuator/health");
      if (!res.ok) throw new Error(`API 응답 ${res.status}`);
      return (await res.json()) as { status: string };
    },
  });

  return (
    <main className="mx-auto max-w-xl p-8">
      <h1 className="text-2xl font-bold">AdFlow</h1>
      <p className="mt-4">
        API 연결:{" "}
        {health.isPending ? "확인하는 중이에요" : health.isError ? `연결되지 않았어요 (${health.error.message})` : health.data.status}
      </p>
    </main>
  );
}
