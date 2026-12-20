import React, { createContext, useEffect, useRef, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { applyPrefs, readPrefs, savePrefs, A11yPrefs } from './a11y';
import { applyConsent, getConsent, saveConsent } from './consent';
import { Icon } from './Icon';
import { brandSub, setting, telHref, useSite, wa } from '../site-context';

/* ---------------- Accessibility / utility bar (GIGW) ---------------- */

const UtilityBar = () => {
  const [prefs, setPrefs] = useState<A11yPrefs>(readPrefs);
  const [q, setQ] = useState('');
  const navigate = useNavigate();
  const update = (p: A11yPrefs) => {
    setPrefs(p);
    savePrefs(p);
    applyPrefs(p);
  };
  const fs = prefs.fs || 'md';
  return (
    <div className="util-bar">
      <div className="container">
        <ul className="util-links">
          <li>
            <a href="#main-content">Skip to main content</a>
          </li>
          <li>
            <Link to="/screen-reader-access">Screen Reader Access</Link>
          </li>
        </ul>
        <div className="util-tools">
          <div className="fs-group" role="group" aria-label="Text size">
            {(['sm', 'md', 'lg'] as const).map(v => (
              <button
                key={v}
                type="button"
                className="util-btn"
                aria-pressed={fs === v}
                aria-label={v === 'sm' ? 'Decrease text size' : v === 'md' ? 'Normal text size' : 'Increase text size'}
                onClick={() => update({ ...prefs, fs: v === 'md' ? '' : v })}
              >
                {v === 'sm' ? 'A-' : v === 'md' ? 'A' : 'A+'}
              </button>
            ))}
          </div>
          <button type="button" className="util-btn" aria-pressed={!!prefs.hc} onClick={() => update({ ...prefs, hc: !prefs.hc })}>
            High contrast
          </button>
          <form
            className="util-search"
            role="search"
            action="/search"
            method="get"
            onSubmit={e => {
              e.preventDefault();
              navigate(`/search?q=${encodeURIComponent(q.trim())}`);
            }}
          >
            <label htmlFor="util-q" className="visually-hidden">
              Search this website
            </label>
            <input id="util-q" name="q" type="search" placeholder="Search" maxLength={80} value={q} onChange={e => setQ(e.target.value)} />
            <button type="submit" className="util-btn" aria-label="Search">
              <Icon name="arrow" size={16} />
            </button>
          </form>
        </div>
      </div>
    </div>
  );
};

/* ---------------- Header with dropdowns ---------------- */

const SubMenu = ({
  id,
  label,
  to,
  items,
  active,
}: {
  id: string;
  label: string;
  to: string;
  items: { to: string; label: string }[];
  active: boolean;
}) => {
  const [open, setOpen] = useState(false);
  const ref = useRef<HTMLLIElement>(null);
  const btn = useRef<HTMLButtonElement>(null);
  useEffect(() => {
    const onDoc = (e: MouseEvent) => ref.current && !ref.current.contains(e.target as Node) && setOpen(false);
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape' && open) {
        setOpen(false);
        btn.current?.focus();
      }
    };
    document.addEventListener('click', onDoc);
    document.addEventListener('keydown', onKey);
    return () => {
      document.removeEventListener('click', onDoc);
      document.removeEventListener('keydown', onKey);
    };
  }, [open]);
  return (
    <li className="has-sub" ref={ref}>
      <Link to={to} aria-current={active ? 'page' : undefined}>
        {label}
      </Link>
      <button
        ref={btn}
        type="button"
        className="sub-toggle"
        aria-expanded={open}
        aria-controls={id}
        aria-label={`Show ${label.toLowerCase()} menu`}
        onClick={() => setOpen(!open)}
      >
        <Icon name="chev" size={16} />
      </button>
      <ul id={id} className="sub-menu" hidden={!open}>
        {items.map(i => (
          <li key={i.to}>
            <Link to={i.to} onClick={() => setOpen(false)}>
              {i.label}
            </Link>
          </li>
        ))}
        <li className="sub-all">
          <Link to={to} onClick={() => setOpen(false)}>
            All {label.toLowerCase()}
          </Link>
        </li>
      </ul>
    </li>
  );
};

const Header = () => {
  const { site } = useSite();
  const { pathname } = useLocation();
  const [open, setOpen] = useState(false);
  useEffect(() => setOpen(false), [pathname]);
  const section = pathname === '/' ? 'home' : pathname.split('/')[1];
  return (
    <header className="site-header">
      <div className="container header-inner">
        <Link className="brand" to="/" aria-label={`${setting(site, 'company_name', 'Rivya Info Solutions LLP')} home`}>
          <img src="/content/public-site/img/logo.png" alt="" width={44} height={42} />
          <span className="brand-text">
            <span className="brand-name">{setting(site, 'brand_short', 'Rivya')}</span>
            <span className="brand-sub">{brandSub(site)}</span>
          </span>
        </Link>
        <button type="button" className="nav-toggle" aria-expanded={open} aria-controls="primary-nav" onClick={() => setOpen(!open)}>
          <Icon name="menu" size={20} />
          <span>Menu</span>
        </button>
        <nav id="primary-nav" className={`primary-nav${open ? ' is-open' : ''}`} aria-label="Main">
          <ul className="nav-list">
            <li>
              <Link to="/" aria-current={section === 'home' ? 'page' : undefined}>
                Home
              </Link>
            </li>
            <li>
              <Link to="/about" aria-current={section === 'about' ? 'page' : undefined}>
                About Us
              </Link>
            </li>
            <SubMenu
              id="sub-services"
              label="Services"
              to="/services"
              active={section === 'services'}
              items={(site?.services ?? []).map(s => ({ to: `/services/${s.slug}`, label: s.title }))}
            />
            <SubMenu
              id="sub-products"
              label="Products"
              to="/products"
              active={section === 'products'}
              items={(site?.products ?? []).map(s => ({ to: `/products/${s.slug}`, label: s.title }))}
            />
            <li>
              <Link to="/contact" aria-current={section === 'contact' ? 'page' : undefined}>
                Contact
              </Link>
            </li>
            <li className="nav-cta-item">
              <Link className="nav-cta" to="/contact">
                Get a Quote
              </Link>
            </li>
          </ul>
        </nav>
      </div>
    </header>
  );
};

/* ---------------- Footer ---------------- */

const SOCIALS: [string, string, string][] = [
  ['social_linkedin', 'LinkedIn', 'linkedin'],
  ['social_x', 'X (Twitter)', 'xsocial'],
  ['social_facebook', 'Facebook', 'facebook'],
  ['social_instagram', 'Instagram', 'instagram'],
  ['social_youtube', 'YouTube', 'youtube'],
];

const POLICIES: [string, string][] = [
  ['/privacy-policy', 'Privacy Policy'],
  ['/terms-and-conditions', 'Terms & Conditions'],
  ['/cookie-policy', 'Cookie Policy'],
  ['/copyright-policy', 'Copyright Policy'],
  ['/hyperlinking-policy', 'Hyperlinking Policy'],
  ['/disclaimer', 'Disclaimer'],
  ['/accessibility-statement', 'Accessibility'],
  ['/help', 'Help'],
  ['/sitemap', 'Sitemap'],
];

const Footer = ({ onCookieSettings }: { onCookieSettings: () => void }) => {
  const { site } = useSite();
  const company = setting(site, 'company_name', 'Rivya Info Solutions LLP');
  const socials = SOCIALS.filter(([k]) => /^https:\/\//.test(setting(site, k)));
  return (
    <footer className="site-footer">
      <div className="container">
        <div className="footer-main">
          <div className="footer-brand-col">
            <Link className="brand brand-light" to="/" aria-label={`${company} home`}>
              <img src="/content/public-site/img/logo.png" alt="" width={44} height={42} />
              <span className="brand-text">
                <span className="brand-name">{setting(site, 'brand_short', 'Rivya')}</span>
                <span className="brand-sub">{brandSub(site)}</span>
              </span>
            </Link>
            <p className="footer-tagline">{setting(site, 'tagline')}</p>
            {setting(site, 'footer_blurb') && <p className="footer-blurb">{setting(site, 'footer_blurb')}</p>}
            {socials.length > 0 && (
              <ul className="social-list" aria-label="Follow us">
                {socials.map(([k, label, icon]) => (
                  <li key={k}>
                    <a className="ext" href={setting(site, k)} rel="noopener noreferrer" target="_blank" aria-label={label}>
                      <Icon name={icon} size={18} />
                    </a>
                  </li>
                ))}
              </ul>
            )}
          </div>
          <nav className="footer-col" aria-labelledby="f-services">
            <h2 id="f-services">Services</h2>
            <ul>
              {(site?.services ?? []).map(s => (
                <li key={s.slug}>
                  <Link to={`/services/${s.slug}`}>{s.title}</Link>
                </li>
              ))}
            </ul>
          </nav>
          <nav className="footer-col" aria-labelledby="f-company">
            <h2 id="f-company">Company</h2>
            <ul>
              <li>
                <Link to="/about">About Us</Link>
              </li>
              <li>
                <Link to="/products">Products</Link>
              </li>
              {(site?.products ?? []).map(pr => (
                <li key={pr.slug}>
                  <Link to={`/products/${pr.slug}`}>{pr.title}</Link>
                </li>
              ))}
              <li>
                <Link to="/contact">Contact</Link>
              </li>
            </ul>
          </nav>
          <div className="footer-col">
            <h2>Get in touch</h2>
            <ul className="footer-contact">
              <li>
                <Icon name="pin" size={18} />
                <span>{setting(site, 'address')}</span>
              </li>
              <li>
                <Icon name="mail" size={18} />
                <a href={`mailto:${setting(site, 'email')}`}>{setting(site, 'email')}</a>
              </li>
              <li>
                <Icon name="phone" size={18} />
                <a href={telHref(setting(site, 'phone'))}>{setting(site, 'phone')}</a>
              </li>
            </ul>
          </div>
        </div>
        <nav className="footer-policies" aria-label="Policies and help">
          <ul>
            {POLICIES.map(([to, label]) => (
              <li key={to}>
                <Link to={to}>{label}</Link>
              </li>
            ))}
            <li>
              <button type="button" className="link-btn" onClick={onCookieSettings}>
                Cookie settings
              </button>
            </li>
          </ul>
        </nav>
        <div className="footer-bottom">
          <span>
            &copy; {new Date().getFullYear()} {company}. All rights reserved.
            {setting(site, 'llpin') && !setting(site, 'llpin').startsWith('[') ? ` LLPIN: ${setting(site, 'llpin')}` : ''}
            {setting(site, 'gstin') ? ` GSTIN: ${setting(site, 'gstin')}` : ''}
          </span>
          {site?.lastUpdated && <span>Last updated: {site.lastUpdated}</span>}
        </div>
      </div>
    </footer>
  );
};

/* ---------------- Cookie consent ---------------- */

export const CookieConsent = ({ dialogOpen, setDialogOpen }: { dialogOpen: boolean; setDialogOpen: (v: boolean) => void }) => {
  const { site } = useSite();
  const gaId = setting(site, 'analytics_ga4_id');
  const [banner, setBanner] = useState(() => getConsent() === null);
  const [analytics, setAnalytics] = useState(() => !!getConsent()?.analytics);
  const dlg = useRef<HTMLDialogElement>(null);

  useEffect(() => applyConsent(getConsent(), gaId), [gaId]);
  useEffect(() => {
    const d = dlg.current;
    if (!d) return;
    if (dialogOpen && !d.open) {
      setAnalytics(!!getConsent()?.analytics);
      if (typeof d.showModal === 'function') d.showModal();
      else d.setAttribute('open', '');
    } else if (!dialogOpen && d.open) {
      d.close();
    }
  }, [dialogOpen]);

  const choose = (a: boolean) => {
    saveConsent(a, gaId);
    setBanner(false);
    setDialogOpen(false);
  };

  return (
    <>
      {banner && (
        <section className="cookie-banner" aria-labelledby="cookie-title">
          <h2 id="cookie-title">Your cookie choice</h2>
          <p>
            {gaId
              ? 'We use strictly necessary storage to make this website work. With your permission, we would also like to use analytics cookies to understand how visitors use the site. We do not use advertising cookies.'
              : 'We use only strictly necessary storage to make this website work. We do not use analytics or advertising cookies. If analytics is added in future, it will run only if you allow it.'}{' '}
            You can change your choice at any time through Cookie settings. Read our <Link to="/cookie-policy">Cookie Policy</Link>.
          </p>
          <div className="cookie-actions">
            <button type="button" className="cookie-btn cookie-btn-solid" onClick={() => choose(true)}>
              Accept all
            </button>
            <button type="button" className="cookie-btn cookie-btn-solid" onClick={() => choose(false)}>
              Reject all
            </button>
            <button type="button" className="cookie-btn" onClick={() => setDialogOpen(true)}>
              Manage settings
            </button>
          </div>
        </section>
      )}
      <dialog ref={dlg} className="cookie-dialog" aria-labelledby="cookie-dialog-title" onClose={() => setDialogOpen(false)}>
        <div className="cookie-dialog-inner">
          <h2 id="cookie-dialog-title">Cookie settings</h2>
          <p>Choose which cookies you allow. Your choice is saved for 180 days.</p>
          <div className="cookie-cat">
            <div className="cookie-cat-head">
              <h3>Strictly necessary</h3>
              <span className="always">Always on</span>
            </div>
            <p>Remember your cookie choice and display settings. These do not identify you.</p>
          </div>
          <div className="cookie-cat">
            <div className="cookie-cat-head">
              <h3>
                <label htmlFor="cookie-analytics">Analytics</label>
              </h3>
              <span className="switch">
                <input type="checkbox" id="cookie-analytics" checked={analytics} onChange={e => setAnalytics(e.target.checked)} /> Allow
              </span>
            </div>
            <p>
              {gaId
                ? 'Help us understand which pages are visited, using aggregated statistics. Off unless you allow it.'
                : 'Not currently used on this website. If analytics is added in future, it will run only if you allow it.'}
            </p>
          </div>
          <div className="cookie-actions">
            <button type="button" className="cookie-btn cookie-btn-solid" onClick={() => choose(analytics)}>
              Save my choice
            </button>
            <button type="button" className="cookie-btn cookie-btn-solid" onClick={() => choose(true)}>
              Accept all
            </button>
            <button type="button" className="cookie-btn cookie-btn-solid" onClick={() => choose(false)}>
              Reject all
            </button>
            <button type="button" className="cookie-btn" onClick={() => setDialogOpen(false)}>
              Cancel
            </button>
          </div>
        </div>
      </dialog>
    </>
  );
};

/* ---------------- Page shell ---------------- */

export const CookieSettingsContext = createContext<() => void>(() => undefined);

export const Layout = ({ children }: { children: React.ReactNode }) => {
  const { site } = useSite();
  const { pathname } = useLocation();
  const [dialogOpen, setDialogOpen] = useState(false);
  const firstRender = useRef(true);
  const main = useRef<HTMLElement>(null);

  useEffect(() => applyPrefs(readPrefs()), []);

  // On navigation: scroll to top and move focus to the page for screen-reader users.
  useEffect(() => {
    if (firstRender.current) {
      firstRender.current = false;
      return;
    }
    window.scrollTo(0, 0);
    main.current?.focus({ preventScroll: true });
  }, [pathname]);

  // Subtle reveal-on-scroll animation (skipped when the visitor prefers reduced motion).
  useEffect(() => {
    const els = Array.from(document.querySelectorAll<HTMLElement>('.reveal:not(.is-in)'));
    const reduce = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
    if (reduce || !('IntersectionObserver' in window)) {
      els.forEach(el => el.classList.add('is-in'));
      return;
    }
    const io = new IntersectionObserver(
      entries =>
        entries.forEach(en => {
          if (en.isIntersecting) {
            en.target.classList.add('is-in');
            io.unobserve(en.target);
          }
        }),
      { rootMargin: '0px 0px -8% 0px' },
    );
    els.forEach((el, i) => {
      el.style.transitionDelay = `${(i % 4) * 70}ms`;
      io.observe(el);
    });
    return () => io.disconnect();
  });

  const waHref = wa(site, `Hello ${setting(site, 'brand_short', 'Rivya')}, I would like to know more about your services.`);

  return (
    <CookieSettingsContext.Provider value={() => setDialogOpen(true)}>
      <UtilityBar />
      <Header />
      <main id="main-content" tabIndex={-1} ref={main}>
        {children}
      </main>
      <Footer onCookieSettings={() => setDialogOpen(true)} />
      {waHref && (
        <a className="wa-float ext" href={waHref} rel="noopener noreferrer" target="_blank" aria-label="Chat with us on WhatsApp">
          <Icon name="whatsapp" size={26} />
          <span>WhatsApp</span>
        </a>
      )}
      <CookieConsent dialogOpen={dialogOpen} setDialogOpen={setDialogOpen} />
    </CookieSettingsContext.Provider>
  );
};
