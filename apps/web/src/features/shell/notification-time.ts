export function notificationTime(createdAt: string, now: Date) {
  const created = new Date(createdAt);
  const seconds = Math.max(0, Math.floor((now.getTime() - created.getTime()) / 1000));
  if (seconds < 60) return "방금";
  if (seconds < 3600) return `${Math.floor(seconds / 60)}분 전`;
  if (created.toDateString() === now.toDateString()) return `${Math.floor(seconds / 3600)}시간 전`;
  const yesterday = new Date(now);
  yesterday.setDate(yesterday.getDate() - 1);
  if (created.toDateString() === yesterday.toDateString()) return "어제";
  return `${created.getMonth() + 1}월 ${created.getDate()}일`;
}
