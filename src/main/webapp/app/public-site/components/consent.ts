/** Cookie consent storage and optional Google Analytics loading (only after consent). */
const NAME = 'rivya_consent';
const DAYS = 180;
export interface Consent {
  v: number;
  necessary: true;
  analytics: boolean;
  ts: string;
}
export const getConsent = (): Consent | null => {
  const m = document.cookie.match(new RegExp(`(?:^|; )${NAME}=([^;]*)`));
  if (!m) return null;
  try {
    return JSON.parse(decodeURIComponent(m[1])) as Consent;
  } catch {
    return null;
  }
};
let gaLoaded = false;
export const applyConsent = (c: Consent | null, gaId: string) => {
  if (c?.analytics && gaId && !gaLoaded) {
    gaLoaded = true;
    const s = document.createElement('script');
    s.async = true;
    s.src = `https://www.googletagmanager.com/gtag/js?id=${encodeURIComponent(gaId)}`;
    document.head.appendChild(s);
    const w = window as unknown as { dataLayer: unknown[]; gtag: (...args: unknown[]) => void };
    w.dataLayer = w.dataLayer || [];

    w.gtag = function gtag() {
      // gtag requires the real arguments object
      // eslint-disable-next-line prefer-rest-params
      w.dataLayer.push(arguments);
    };
    w.gtag('js', new Date());
    w.gtag('config', gaId, { anonymize_ip: true });
  }
  if (c && !c.analytics) {
    document.cookie.split('; ').forEach(k => {
      const n = k.split('=')[0];
      if (/^_ga/.test(n)) {
        document.cookie = `${n}=; Max-Age=0; Path=/`;
        document.cookie = `${n}=; Max-Age=0; Path=/; Domain=.${location.hostname.replace(/^www\./, '')}`;
      }
    });
  }
};
export const saveConsent = (analytics: boolean, gaId: string): Consent => {
  const v: Consent = { v: 1, necessary: true, analytics, ts: new Date().toISOString() };
  const secure = location.protocol === 'https:' ? '; Secure' : '';
  document.cookie = `${NAME}=${encodeURIComponent(JSON.stringify(v))}; Max-Age=${DAYS * 86400}; Path=/; SameSite=Lax${secure}`;
  applyConsent(v, gaId);
  return v;
};
