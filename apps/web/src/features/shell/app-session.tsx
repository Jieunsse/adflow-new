"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { api } from "@/lib/api";

export async function fetchCurrentMember() {
    const response = await api.GET("/api/me");
    if (response.response.status === 401) return null;
    if (!response.response.ok || !response.data) throw new Error("로그인 상태를 확인하지 못했어요");
    return response.data;
}

export function AppSession({ children }: { children: React.ReactNode }) {
  const router = useRouter();
  const me = useQuery({ queryKey: ["me"], queryFn: fetchCurrentMember });

  useEffect(() => {
    if (me.data === null) router.replace("/");
  }, [me.data, router]);

  if (me.isPending) return <p role="status">로그인 상태를 확인하고 있어요</p>;
  if (me.isError) return <div role="alert">로그인 상태를 확인하지 못했어요 <button type="button" onClick={() => me.refetch()}>다시 시도</button></div>;
  if (!me.data) return null;
  return children;
}
