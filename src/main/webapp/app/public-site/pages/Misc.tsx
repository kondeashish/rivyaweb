import React, { useContext, useEffect, useState } from 'react';
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { api, PageView, SearchResult, SitemapView } from '../api';
import { CmsHtml, LoadError, Loading, PageHero } from '../components/Blocks';
import { CookieSettingsContext } from '../components/Layout';
import { usePageMeta } from '../components/usePageMeta';
import { setting, usePageData, useSite } from '../site-context';

export const NotFound = () => {
  const { site } = useSite();
  usePageMeta(site, 'Page not found', undefined, true);
  return (
    <>
      <PageHero title="Page not found" lead="The page you asked for does not exist or has moved." />
      <div className="container">
        <div className="prose page-prose">
          <p>Check the address for typing errors, or try one of these:</p>
          <ul>
            <li>
              <Link to="/">Home page</Link>
            </li>
            <li>
              <Link to="/services">Services</Link>
            </li>
            <li>
              <Link to="/products">Products</Link>
            </li>
            <li>
              <Link to="/sitemap">Sitemap</Link>
            </li>
          </ul>
        </div>
      </div>
    </>
  );
};

export const PolicyPage = () => {
  const { slug = '' } = useParams();
  const { site } = useSite();
  const openCookies = useContext(CookieSettingsContext);
  const state = usePageData<PageView>('page', `/${slug}`, () => api.page(slug), [slug]);
  usePageMeta(
    site,
    state.status === 'ok' ? state.data.title : state.status === 'notfound' ? 'Page not found' : '',
    state.status === 'ok' ? state.data.metaDescription : undefined,
    state.status === 'notfound',
  );
  if (state.status === 'notfound') return <NotFound />;
  if (state.status === 'error') return <LoadError />;
  if (state.status === 'loading') return <Loading />;
  const p = state.data;
  return (
    <>
      <PageHero title={p.title} />
      <div className="container">
        <div className="prose page-prose">
          {p.updatedAt && <p className="page-meta">Last updated: {p.updatedAt}</p>}
          <CmsHtml html={p.bodyHtml} />
          {p.slug === 'cookie-policy' && (
            <p>
              <button type="button" className="btn btn-primary" onClick={openCookies}>
                Open cookie settings
              </button>
            </p>
          )}
        </div>
      </div>
    </>
  );
};

export const Search = () => {
  const { site } = useSite();
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const q = (params.get('q') ?? '').slice(0, 80);
  const [term, setTerm] = useState(q);
  useEffect(() => setTerm(q), [q]);
  const state = usePageData<{ q: string; results: SearchResult[] }>(
    'search',
    '/search',
    async () => ({ q, results: q ? await api.search(q) : [] }),
    [q],
  );
  usePageMeta(site, 'Search', undefined, !!q);
  return (
    <>
      <PageHero title="Search" />
      <div className="container">
        <div className="prose page-prose">
          <form
            className="search-form"
            role="search"
            onSubmit={e => {
              e.preventDefault();
              navigate(`/search?q=${encodeURIComponent(term.trim())}`);
            }}
          >
            <label htmlFor="search-q" className="visually-hidden">
              Search this website
            </label>
            <input
              id="search-q"
              type="search"
              maxLength={80}
              value={term}
              onChange={e => setTerm(e.target.value)}
              placeholder="Enter a word or phrase"
            />
            <button type="submit" className="btn btn-primary">
              Search
            </button>
          </form>
          {!q && <p>Enter a word to search services, products and pages on this website.</p>}
          {q && state.status === 'loading' && <Loading />}
          {q && state.status === 'ok' && (
            <>
              <p role="status">
                {state.data.results.length} {state.data.results.length === 1 ? 'result' : 'results'} for “{q}”.
              </p>
              {state.data.results.length === 0 && (
                <p>
                  Try a different word, or browse the <Link to="/sitemap">sitemap</Link>.
                </p>
              )}
              <ul className="search-results">
                {state.data.results.map(r => (
                  <li key={r.url}>
                    <span className="prod-cat">{r.type}</span>
                    <Link to={r.url}>{r.title}</Link>
                    <p>{r.text}</p>
                  </li>
                ))}
              </ul>
            </>
          )}
        </div>
      </div>
    </>
  );
};

export const Sitemap = () => {
  const { site } = useSite();
  const state = usePageData<SitemapView>('sitemap', '/sitemap', api.sitemap);
  usePageMeta(site, 'Sitemap', 'All pages on this website.');
  return (
    <>
      <PageHero title="Sitemap" />
      <div className="container">
        {state.status === 'loading' && <Loading />}
        {state.status === 'ok' && (
          <div className="prose page-prose sitemap-cols">
            <section>
              <h2>Main pages</h2>
              <ul>
                <li>
                  <Link to="/">Home</Link>
                </li>
                <li>
                  <Link to="/about">About Us</Link>
                </li>
                <li>
                  <Link to="/services">Services</Link>
                </li>
                <li>
                  <Link to="/products">Products</Link>
                </li>
                <li>
                  <Link to="/contact">Contact Us</Link>
                </li>
                <li>
                  <Link to="/search">Search</Link>
                </li>
              </ul>
            </section>
            <section>
              <h2>Services</h2>
              <ul>
                {state.data.services.map(s => (
                  <li key={s.slug}>
                    <Link to={`/services/${s.slug}`}>{s.title}</Link>
                  </li>
                ))}
              </ul>
            </section>
            {state.data.products.length > 0 && (
              <section>
                <h2>Products</h2>
                <ul>
                  {state.data.products.map(s => (
                    <li key={s.slug}>
                      <Link to={`/products/${s.slug}`}>{s.title}</Link>
                    </li>
                  ))}
                </ul>
              </section>
            )}
            <section>
              <h2>Policies and help</h2>
              <ul>
                {state.data.pages.map(s => (
                  <li key={s.slug}>
                    <Link to={`/${s.slug}`}>{s.title}</Link>
                  </li>
                ))}
              </ul>
            </section>
          </div>
        )}
      </div>
    </>
  );
};

export const ThankYou = () => {
  const { site } = useSite();
  usePageMeta(site, 'Thank you', undefined, true);
  return (
    <>
      <PageHero title="Thank you" />
      <div className="container">
        <div className="prose page-prose">
          <p className="lead-text">
            Thank you for contacting {setting(site, 'company_name', 'us')}. We have received your enquiry, and a member of our team will get
            back to you shortly.
          </p>
          <div className="btn-row">
            <Link className="btn btn-primary" to="/">
              Back to home
            </Link>
            <Link className="btn btn-outline" to="/products">
              Explore our products
            </Link>
          </div>
        </div>
      </div>
    </>
  );
};
