"use client";

import { trackDemoStart } from "./demo-event";

export function DemoStartButton({ disabled, className, onClick, onStarted }: {
  disabled: boolean;
  className: string;
  onClick: () => Promise<void>;
  onStarted: () => void;
}) {
  return <button type="button" className={className} disabled={disabled} onClick={async () => {
    try { await onClick(); } catch { return; }
    trackDemoStart();
    onStarted();
  }}>데모로 둘러보기</button>;
}
