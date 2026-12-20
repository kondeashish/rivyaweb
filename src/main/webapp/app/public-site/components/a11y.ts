/** Text size and high-contrast preferences (GIGW), stored only on this device. */
const KEY = 'rivya_a11y';
export interface A11yPrefs {
  fs?: '' | 'sm' | 'lg';
  hc?: boolean;
}
export const readPrefs = (): A11yPrefs => {
  try {
    return JSON.parse(localStorage.getItem(KEY) || '{}') as A11yPrefs;
  } catch {
    return {};
  }
};
export const savePrefs = (p: A11yPrefs) => {
  try {
    localStorage.setItem(KEY, JSON.stringify(p));
  } catch {
    // storage unavailable: preference lasts for this page only
  }
};
export const applyPrefs = (p: A11yPrefs) => {
  const root = document.documentElement;
  root.classList.remove('fs-sm', 'fs-lg');
  if (p.fs === 'sm' || p.fs === 'lg') root.classList.add(`fs-${p.fs}`);
  root.classList.toggle('hc', !!p.hc);
};
