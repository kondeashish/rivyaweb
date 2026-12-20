import { useEffect } from 'react';
import { SiteInfo } from '../api';
import { setting } from '../site-context';

const setMeta = (attr: 'name' | 'property', key: string, value: string) => {
  let el = document.head.querySelector<HTMLMetaElement>(`meta[${attr}="${key}"]`);
  if (!el) {
    el = document.createElement('meta');
    el.setAttribute(attr, key);
    document.head.appendChild(el);
  }
  el.setAttribute('content', value);
};

/** Keeps the document title and meta tags in step during client-side navigation. */
export const usePageMeta = (site: SiteInfo | null, title: string, description?: string, noindex = false) => {
  useEffect(() => {
    if (!site) return;
    const company = setting(site, 'company_name', 'Rivya Info Solutions LLP');
    const full = title ? `${title} | ${company}` : `${company} | ${setting(site, 'tagline')}`;
    const desc = description || setting(site, 'seo_description');
    document.title = full;
    setMeta('name', 'description', desc);
    setMeta('property', 'og:title', full);
    setMeta('property', 'og:description', desc);
    setMeta('property', 'og:url', window.location.origin + window.location.pathname);
    const robots = document.head.querySelector('meta[name="robots"]');
    if (noindex) setMeta('name', 'robots', 'noindex');
    else if (robots) robots.remove();
    let canonical = document.head.querySelector<HTMLLinkElement>('link[rel="canonical"]');
    if (!canonical) {
      canonical = document.createElement('link');
      canonical.rel = 'canonical';
      document.head.appendChild(canonical);
    }
    canonical.href = window.location.origin + window.location.pathname;
  }, [site, title, description, noindex]);
};
