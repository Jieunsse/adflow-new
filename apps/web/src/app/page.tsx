"use client";

import { useQuery } from "@tanstack/react-query";
import { useQueryClient } from "@tanstack/react-query";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { api } from "@/lib/api";
import { DemoStartButton } from "@/features/shell/demo-start-button";

// 스캐폴딩 확인용 첫 화면. 웹 → /api 프록시 → Spring 연결이 살아 있는지만 보여준다.
export default function Home() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const [starting, setStarting] = useState(false);
  const [startError, setStartError] = useState(false);
  const health = useQuery({
    queryKey: ["health"],
    queryFn: async () => {
      const res = await api.GET("/api/actuator/health" as never);
      if (!res.response.ok) throw new Error("API 상태를 확인하지 못했어요");
      return res.data as unknown as { status: string };
    },
  });

  return (
    <main className="mx-auto max-w-xl p-8">
      <h1 className="text-2xl font-bold">AdFlow</h1>
      <p className="mt-4">
        API 연결:{" "}
        {health.isPending ? "확인하는 중이에요" : health.isError ? `연결되지 않았어요 (${health.error.message})` : health.data.status}
      </p>
      <DemoStartButton className="mt-6 rounded-sm bg-primary-default px-4 py-3 text-[14px] leading-5 font-medium text-fg-on-primary" disabled={starting || !health.isSuccess} onClick={async () => {
        setStarting(true);
        setStartError(false);
        try {
          const result = await api.POST("/api/demo/start");
          if (!result.response.ok) throw new Error("데모를 시작하지 못했어요");
          await queryClient.cancelQueries({ predicate: (query) => ["me", "brands", "notifications"].includes(String(query.queryKey[0])) });
          queryClient.removeQueries({ predicate: (query) => ["me", "brands", "notifications"].includes(String(query.queryKey[0])) });
        } catch (error) {
          setStartError(true);
          throw error;
        } finally {
          setStarting(false);
        }
      }} onStarted={() => router.push("/app")} />
      {startError && <p role="alert">데모를 시작하지 못했어요. 다시 시도해 주세요.</p>}
    </main>
  );
}
