import React, { createContext, useContext, useEffect, useRef, useState } from 'react';
import { api, NotFoundError, SiteInfo } from './api';

/** Data the server embedded in the page (#rivya-initial) for the first render. */
export interface InitialData {
  path: string;
  query: string;
  status: number;
  kind: string;
  site: SiteInfo;
  data: unknown;
}

export const readInitialData = (): InitialData | null => {
  const el = document.getElementById('rivya-initial');
  if (!el?.textContent) return null;
  try {
    return JSON.parse(el.textContent) as InitialData;
  } catch {
    return null;
  }
};

interface Ctx {
  site: SiteInfo | null;
  initial: InitialData | null;
  peekInitial: (kind: string, path: string) => unknown;
  markInitialUsed: () => void;
}

const SiteContext = createContext<Ctx>({ site: null, initial: null, peekInitial: () => undefined, markInitialUsed: () => undefined });

export const SiteProvider = ({ initial, children }: { initial: InitialData | null; children: React.ReactNode }) => {
  const [site, setSite] = useState<SiteInfo | null>(initial?.site ?? null);
  const used = useRef(false);

  useEffect(() => {
    if (!site) {
      api
        .site()
        .then(setSite)
        .catch(() => undefined);
    }
  }, []);

  /** Server-embedded data, only for the first page shown and only if it belongs to that page. */
  const peekInitial = (kind: string, path: string) =>
    !used.current && initial && initial.kind === kind && initial.path === path ? initial.data : undefined;
  const markInitialUsed = () => {
    used.current = true;
  };

  return <SiteContext.Provider value={{ site, initial, peekInitial, markInitialUsed }}>{children}</SiteContext.Provider>;
};

export const useSite = () => useContext(SiteContext);

export const setting = (site: SiteInfo | null, key: string, fallback = ''): string => {
  const v = site?.settings?.[key];
  return v && v.trim() !== '' ? v : fallback;
};

/** True when a setting holds a real value (not empty and not a [placeholder]). */
export const filled = (site: SiteInfo | null, key: string): boolean => {
  const v = setting(site, key).trim();
  return v !== '' && !v.startsWith('[');
};

export type LoadState<T> = { status: 'loading' } | { status: 'ok'; data: T } | { status: 'notfound' } | { status: 'error' };

/** Loads page data, using server-embedded data for the first render when available. */
export function usePageData<T>(kind: string, path: string, loader: () => Promise<T>, deps: unknown[] = []): LoadState<T> {
  const { peekInitial, markInitialUsed } = useSite();
  const embedded = useRef(peekInitial(kind, path));
  const [state, setState] = useState<LoadState<T>>(() =>
    embedded.current !== undefined ? { status: 'ok', data: embedded.current as T } : { status: 'loading' },
  );

  useEffect(() => {
    markInitialUsed();
    if (embedded.current !== undefined) {
      embedded.current = undefined; // use the embedded data once; later changes fetch from the API
      return undefined;
    }
    let alive = true;
    setState({ status: 'loading' });
    loader()
      .then(data => alive && setState({ status: 'ok', data }))
      .catch(e => alive && setState({ status: e instanceof NotFoundError ? 'notfound' : 'error' }));
    return () => {
      alive = false;
    };
  }, deps);

  return state;
}

export function wa(site: SiteInfo | null, text = ''): string {
  const num = setting(site, 'whatsapp_number').replace(/\D+/g, '');
  if (!num) return '';
  return `https://wa.me/${num}${text ? `?text=${encodeURIComponent(text)}` : ''}`;
}

/** "Info Solutions LLP" from company "Rivya Info Solutions LLP" and brand "Rivya". */
export const brandSub = (site: SiteInfo | null): string => {
  const company = setting(site, 'company_name').trim();
  const brand = setting(site, 'brand_short').trim();
  return brand && company.startsWith(brand) ? company.slice(brand.length).trim() : '';
};

export const telHref = (phone: string) => `tel:${phone.replace(/[^0-9+]/g, '')}`;
