import Script from "next/script";

const GA_ID = process.env.NEXT_PUBLIC_GA_ID;
const CLARITY_ID = process.env.NEXT_PUBLIC_CLARITY_ID;

// ID 가 인라인 스크립트에 그대로 들어가므로 형식이 맞을 때만 넣는다.
const validGa = GA_ID && /^G-[A-Z0-9]+$/.test(GA_ID);
const validClarity = CLARITY_ID && /^[a-z0-9]+$/.test(CLARITY_ID);

/** 측정 ID 환경변수가 있을 때만 GA4·Clarity 를 넣는다. 로컬에서는 비워 두어 기록이 섞이지 않게 한다. */
export function Analytics() {
  return (
    <>
      {validGa && (
        <>
          <Script src={`https://www.googletagmanager.com/gtag/js?id=${GA_ID}`} strategy="afterInteractive" />
          <Script id="ga4" strategy="afterInteractive">
            {`window.dataLayer=window.dataLayer||[];function gtag(){dataLayer.push(arguments)}gtag('js',new Date());gtag('config','${GA_ID}');`}
          </Script>
        </>
      )}
      {validClarity && (
        <Script id="clarity" strategy="afterInteractive">
          {`(function(c,l,a,r,i,t,y){c[a]=c[a]||function(){(c[a].q=c[a].q||[]).push(arguments)};t=l.createElement(r);t.async=1;t.src="https://www.clarity.ms/tag/"+i;y=l.getElementsByTagName(r)[0];y.parentNode.insertBefore(t,y);})(window,document,"clarity","script","${CLARITY_ID}");`}
        </Script>
      )}
    </>
  );
}
