export const baseDate = new Date(2025, 10, 11);

export const decisions = [
  { kind: "광고 멈춤", status: "blocked", title: "하루공방 광고가 멈췄어요", detail: "하루 예산 40,000원인데 96,000원을 썼어요", action: "확인하기" },
  { kind: "승인 대기", status: "waiting", title: "실험 2건이 승인을 기다려요", detail: "예상 총비용은 700,000원이에요", action: "검토하기" },
  { kind: "다음 실험", status: "quiet", title: "다음은 이미지만 바꿔 봐요", detail: "헤드라인 실험에서 클릭률이 0.6%p 올랐어요", action: "실험 만들기" },
] as const;

export const experiments = [
  { title: "첫 장면을 사용 장면으로 바꿔요", brand: "모모커피", minImpressions: 5_000, variants: [{ impressions: 3_100 }, { impressions: 3_100 }] },
  { title: "헤드라인에 당일 배송을 넣어요", brand: "오늘의꽃", minImpressions: 5_000, variants: [{ impressions: 5_000 }, { impressions: 5_000 }] },
  { title: "제품 사진을 손에 든 컷으로 바꿔요", brand: "하루공방", minImpressions: 5_000, variants: [{ impressions: 1_900 }, { impressions: 1_900 }] },
];

export const budgets = [
  { brand: "하루공방", spent: 920_000, budgetCap: 1_000_000 },
  { brand: "모모커피", spent: 620_000, budgetCap: 1_000_000 },
  { brand: "오늘의꽃", spent: 310_000, budgetCap: 1_000_000 },
];

export const performance = {
  brand: "모모커피",
  source: "11월 2주",
  metrics: [
    { name: "클릭률", value: "2.4%", delta: 0.6, unit: "%p" },
    { name: "쓴 광고비", value: "352,000원", delta: 0, unit: "원" },
    { name: "구매 전환 (참고)", value: "14건", delta: 3, unit: "건" },
    { name: "3초 시청률", value: "21.0%", delta: -1.2, unit: "%p" },
  ],
} as const;
