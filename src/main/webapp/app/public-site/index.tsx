import React from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import { PublicApp } from './PublicApp';
import { readInitialData, SiteProvider } from './site-context';
import { applyPrefs, readPrefs } from './components/a11y';

const STYLESHEET = '/content/public-site/site.css';

/** Mounts the public website into #root (replacing the server-rendered HTML). */
export const mountPublicSite = (rootEl: HTMLElement) => {
  document.documentElement.classList.remove('no-js');
  document.documentElement.classList.add('js');
  document.documentElement.lang = 'en';
  applyPrefs(readPrefs());
  // The server adds the stylesheet; add it when running under the webpack dev server.
  if (!document.querySelector(`link[href^="${STYLESHEET}"]`)) {
    const link = document.createElement('link');
    link.rel = 'stylesheet';
    link.href = STYLESHEET;
    document.head.appendChild(link);
  }
  const initial = readInitialData();
  createRoot(rootEl).render(
    <BrowserRouter>
      <SiteProvider initial={initial}>
        <PublicApp />
      </SiteProvider>
    </BrowserRouter>,
  );
};
