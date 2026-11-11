// 정적 내보내기라 빌드할 때 값이 박힌다. 배포 주소가 바뀌면 Pages 빌드 환경변수만 바꾼다.
export const SITE_URL = process.env.NEXT_PUBLIC_SITE_URL ?? "https://adflow.pages.dev";

/** 검색에 노출하는 공개 페이지. 페이지를 추가하면 여기에도 넣는다. */
export const PUBLIC_PATHS = ["/"];
