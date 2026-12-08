import { TrendDownIcon, TrendUpIcon } from "@/features/shell/icons";
import { budgetBarRatio, budgetLevel, canJudge, formatDayTitle, formatDelta, formatLastWeek, formatWon, judgementProgress, sortByProgress } from "./home";
import { baseDate, budgets, decisions, experiments, performance } from "./home-data";

const buttonClass = "rounded-sm bg-primary-default px-4 py-3 text-[14px] leading-5 font-medium text-fg-on-primary";
const sectionTitleClass = "text-[18px] leading-7 font-bold text-fg-strong";
const sectionCaptionClass = "text-[12px] leading-[18px] text-fg-muted";

export function HomePage() {
  const sortedExperiments = sortByProgress(experiments, (experiment) => judgementProgress(experiment.variants, experiment.minImpressions));

  return (
    <div className="flex flex-col gap-10 px-12 pt-10 pb-16">
      <header className="flex items-end gap-6">
        <div className="flex-1">
          <p className="text-[12px] leading-4 font-medium text-primary-default">{formatDayTitle(baseDate)}</p>
          <h1 className="mt-2 text-[28px] leading-[38px] font-bold tracking-[-0.084px] text-fg-strong">오늘 결정할 일이 {decisions.length}개 있어요</h1>
          <p className="mt-2 text-[14px] leading-[22px] text-fg-muted">급한 것부터 놓았어요. 끝낸 일은 이 목록에서 사라져요.</p>
        </div>
        <button type="button" className={buttonClass}>실험 만들기</button>
      </header>

      <section aria-labelledby="decisions-heading">
        <div className="mb-4 flex flex-col gap-1">
          <h2 id="decisions-heading" className={sectionTitleClass}>먼저 결정할 것</h2>
          <p className={sectionCaptionClass}>급한 순서로 놓았어요</p>
        </div>
        <div className="flex gap-4">
          {decisions.map((decision) => (
            <article key={decision.title} className="flex h-[190px] flex-1 flex-col gap-3 rounded-md border border-line-default p-5">
              <div className="flex flex-1 flex-col gap-3">
                <span className={`w-fit rounded-xs px-2 py-0.5 text-[12px] leading-4 font-medium ${decision.status === "blocked" ? "bg-status-blocked-chip text-status-blocked-fg" : decision.status === "waiting" ? "bg-status-waiting-chip text-status-waiting-fg" : "bg-status-quiet-chip text-status-quiet-fg"}`}>{decision.kind}</span>
                <h3 className="text-[18px] leading-7 font-bold text-fg-strong">{decision.title}</h3>
                <p className="text-[12px] leading-[18px] text-fg-muted">{decision.detail}</p>
              </div>
              <div className="flex gap-2">
                <button type="button" className={buttonClass}>{decision.action}</button>
                <button type="button" className="rounded-sm border border-line-strong bg-bg-surface px-4 py-3 text-[14px] leading-5 font-medium text-fg-default">나중에</button>
              </div>
            </article>
          ))}
        </div>
      </section>

      <div className="flex gap-6">
        <section aria-labelledby="experiments-heading" className="min-w-0 flex-1">
          <div className="mb-4 flex flex-col gap-1">
            <h2 id="experiments-heading" className={sectionTitleClass}>판정이 가까운 실험</h2>
            <p className={sectionCaptionClass}>노출이 판정 기준에 닿으면 결과가 나와요</p>
          </div>
          <ul className="rounded-md border border-line-default px-5 py-1">
            {sortedExperiments.map((experiment, index) => {
              const progress = judgementProgress(experiment.variants, experiment.minImpressions);
              const judgeable = canJudge(experiment.variants, experiment.minImpressions);
              const impressions = experiment.variants.reduce((total, variant) => total + variant.impressions, 0);
              const target = experiment.variants.length * experiment.minImpressions;
              return (
                <li key={experiment.title} className={`flex items-center gap-6 py-4 ${index < sortedExperiments.length - 1 ? "border-b border-line-subtle" : ""}`}>
                  <div className="min-w-0 flex-1 flex flex-col gap-1">
                    <p className="text-[14px] leading-5 font-medium text-fg-strong">{experiment.title}</p>
                    <p className="text-[12px] leading-[18px] text-fg-muted">{experiment.brand}</p>
                  </div>
                  <div className="w-[280px] shrink-0">
                    <div className="mb-1 flex justify-between text-[12px] leading-[18px]">
                      <span className="text-fg-muted">{judgeable ? "판정할 수 있어요" : "판정까지 노출"}</span>
                      <span className="font-mono text-[14px] leading-5 text-fg-default">{impressions.toLocaleString("ko-KR")} / {target.toLocaleString("ko-KR")}</span>
                    </div>
                    <div className="h-2 overflow-hidden rounded-pill bg-bg-subtle">
                      <div className={`h-full rounded-pill ${judgeable ? "bg-status-done-solid" : "bg-status-progress-solid"}`} style={{ width: `${progress * 100}%` }} />
                    </div>
                  </div>
                </li>
              );
            })}
          </ul>
        </section>

        <section aria-labelledby="budgets-heading" className="w-[380px] shrink-0">
          <div className="mb-4 flex flex-col gap-1">
            <h2 id="budgets-heading" className={sectionTitleClass}>이번 달 예산</h2>
            <p className={sectionCaptionClass}>담당 브랜드 {budgets.length}곳</p>
          </div>
          <ul className="flex flex-col gap-5 rounded-md border border-line-default p-5">
            {budgets.map((budget) => {
              const level = budgetLevel(budget.spent, budget.budgetCap);
              return (
                <li key={budget.brand} className="flex flex-col gap-1">
                  <div className="flex justify-between text-[12px] leading-[18px]">
                    <span className="text-fg-muted">{budget.brand}</span>
                    <span className="font-mono text-[14px] leading-5 text-fg-default">{formatWon(budget.spent)} / {formatWon(budget.budgetCap)}</span>
                  </div>
                  <div className="h-2 overflow-hidden rounded-pill bg-bg-subtle">
                    <div className={`h-full rounded-pill ${level === "normal" ? "bg-primary-default" : level === "waiting" ? "bg-status-waiting-solid" : "bg-status-blocked-solid"}`} style={{ width: `${budgetBarRatio(budget.spent, budget.budgetCap) * 100}%` }} />
                  </div>
                </li>
              );
            })}
          </ul>
        </section>
      </div>

      <section aria-labelledby="performance-heading">
        <div className="mb-4 flex flex-col gap-1">
          <h2 id="performance-heading" className={sectionTitleClass}>{performance.brand} 지난 7일</h2>
          <p className={sectionCaptionClass}>{formatLastWeek(baseDate)}</p>
        </div>
        <div className="flex gap-4">
          {performance.metrics.map((metric) => (
            <article key={metric.name} className="flex h-36 flex-1 flex-col rounded-md border border-line-default p-5">
              <div className="flex flex-1 flex-col gap-1">
                <p className="text-[12px] leading-4 font-medium text-fg-muted">{metric.name}</p>
                <p className="font-mono text-[28px] leading-9 font-medium tracking-[-0.14px] text-fg-strong">{metric.value}</p>
                <div className="flex items-center gap-1 text-[12px] leading-5">
                  {metric.delta > 0 ? <TrendUpIcon className="text-fg-default" /> : metric.delta < 0 ? <TrendDownIcon className="text-fg-default" /> : null}
                  <span className="font-mono text-[14px] leading-5 text-fg-default">{formatDelta(metric.delta, metric.unit)}</span>
                  <span className="text-fg-muted">{metric.delta === 0 ? "지난주와 같아요" : "지난주보다"}</span>
                </div>
              </div>
              <p className="text-[12px] leading-[18px] text-fg-subtle">{performance.source}</p>
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}
