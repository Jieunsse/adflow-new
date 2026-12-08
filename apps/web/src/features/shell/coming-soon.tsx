type ComingSoonProps = { title: string };

export function ComingSoon({ title }: ComingSoonProps) {
  return (
    <div className="px-12 pt-10">
      <h1 className="text-[28px] leading-[38px] font-bold tracking-[-0.084px] text-fg-strong">{title}</h1>
      <p className="mt-2 text-[14px] leading-[22px] text-fg-muted">준비 중이에요</p>
    </div>
  );
}
