/**
 * REPLACES the JHipster-generated app/index.tsx.
 * Move the generated file to app/cms-entry.tsx (unchanged) before adding this one.
 *
 * Public website URLs load the lightweight public site; CMS URLs load the full JHipster app.
 * Each is a separate code-split bundle, so visitors never download the CMS code or Bootstrap styles.
 */
import { isCmsPath } from './public-site/routes-config';

const rootEl = document.getElementById('root');

if (isCmsPath(window.location.pathname)) {
  import(/* webpackChunkName: "cms" */ './cms-entry');
} else {
  import(/* webpackChunkName: "public-site" */ './public-site').then(m => m.mountPublicSite(rootEl));
}
