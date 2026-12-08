"use client";

import Link from "next/link";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/lib/api";
import { useRouter } from "next/navigation";
import { notificationTime } from "./notification-time";

export function NotificationPanel() {
  const queryClient = useQueryClient();
  const router = useRouter();
  const query = useQuery({ queryKey: ["notifications"], queryFn: async () => {
    const result = await api.GET("/api/notifications");
    if (!result.response.ok || !result.data) throw new Error("알림을 불러오지 못했어요");
    return result.data;
  } });
  const read = useMutation({
    mutationFn: async (id?: string) => {
      const result = id ? await api.POST("/api/notifications/{id}/read", { params: { path: { id } } }) : await api.POST("/api/notifications/read-all");
      if (!result.response.ok) throw new Error("읽음 상태를 저장하지 못했어요");
    },
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["notifications"] }),
  });
  const notifications = query.data ?? [];

  return <section aria-label="알림" className="absolute top-14 right-4 z-30 w-[360px] rounded-sm border border-line-default bg-bg-surface shadow-lg">
    <header className="flex items-center justify-between border-b border-line-subtle px-4 py-3">
      <h2 className="text-[14px] font-semibold text-fg-strong">알림</h2>
      <button type="button" onClick={() => read.mutate(undefined)} className="text-[12px] text-primary-default">모두 읽음</button>
    </header>
    {read.isError && <p role="alert" className="px-4 py-2">읽음 상태를 저장하지 못했어요. 다시 시도해 주세요.</p>}
    {query.isPending ? <p role="status" className="px-4 py-8 text-center">알림을 불러오고 있어요</p> : query.isError ? <p role="alert" className="px-4 py-8 text-center">알림을 불러오지 못했어요. <button type="button" onClick={() => query.refetch()}>다시 시도</button></p> : notifications.length ? <ul>{notifications.map((item) => <li key={item.id} className={item.read ? "" : "bg-primary-soft"}>
      <Link href={item.link} onClick={async (event) => { if (!item.read) { event.preventDefault(); try { await read.mutateAsync(item.id); router.push(item.link); } catch { /* 오류는 창에 표시한다. */ } } }} className="flex gap-3 px-4 py-3 hover:bg-bg-subtle">
        <span className="mt-1 size-2 shrink-0 rounded-full bg-primary-default" style={{ opacity: item.read ? 0 : 1 }} />
        <span className="min-w-0 flex-1"><span className="block text-[12px] font-medium text-fg-muted">{item.brandName}</span><span className="mt-1 block text-[14px] text-fg-default">{item.message}</span><span className="mt-1 block text-[12px] text-fg-muted">{notificationTime(item.createdAt, new Date())}</span></span>
      </Link>
    </li>)}</ul> : <p className="px-4 py-8 text-center text-[13px] text-fg-muted">최근 30일 알림이 없어요</p>}
    <footer className="border-t border-line-subtle px-4 py-3 text-center text-[12px] text-fg-muted">최근 30일 알림만 보여요</footer>
  </section>;
}
