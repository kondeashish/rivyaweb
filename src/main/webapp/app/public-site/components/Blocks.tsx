import React from 'react';
import { Link } from 'react-router-dom';
import { Icon } from './Icon';
import { setting, useSite, wa } from '../site-context';

/** Small uppercase label above a heading ("WHAT WE DO"). */
export const Eyebrow = ({ children, light = false }: { children: React.ReactNode; light?: boolean }) =>
  children ? <p className={`eyebrow${light ? ' eyebrow-light' : ''}`}>{children}</p> : null;

/** Centred or left-aligned section heading: eyebrow, title and optional lead text. */
export const SectionHead = ({
  id,
  eyebrow,
  title,
  lead,
  center = false,
  light = false,
  children,
}: {
  id?: string;
  eyebrow?: string;
  title: string;
  lead?: string;
  center?: boolean;
  light?: boolean;
  children?: React.ReactNode;
}) => (
  <div className={`sec-head${center ? ' sec-head-center' : ''}${children ? ' sec-head-split' : ''}`}>
    <div>
      <Eyebrow light={light}>{eyebrow}</Eyebrow>
      <h2 id={id} className="section-title">
        {title}
      </h2>
      {lead && <p className="section-lead">{lead}</p>}
    </div>
    {children}
  </div>
);

/** Highlights the last word of a heading ("…your organisation <em>forward.</em>"). */
export const HighlightLast = ({ text }: { text: string }) => {
  const t = text.trim();
  const i = t.lastIndexOf(' ');
  if (i < 0) return <>{t}</>;
  return (
    <>
      {t.slice(0, i + 1)}
      <span className="text-gradient">{t.slice(i + 1)}</span>
    </>
  );
};

export const PageHero = ({
  title,
  lead,
  kicker,
  crumbs = [],
  crumbLabel,
}: {
  title: string;
  lead?: string;
  kicker?: string;
  crumbs?: [string, string][];
  /** Short name for the breadcrumb when the title is a long sentence. */
  crumbLabel?: string;
}) => (
  <section className="page-hero">
    <div className="page-hero-glow" aria-hidden="true" />
    <div className="container">
      <nav className="breadcrumb" aria-label="Breadcrumb">
        <ol>
          <li>
            <Link to="/">Home</Link>
          </li>
          {crumbs.map(([label, to]) => (
            <li key={to}>
              <Link to={to}>{label}</Link>
            </li>
          ))}
          <li aria-current="page">{crumbLabel ?? title}</li>
        </ol>
      </nav>
      {kicker && <p className="eyebrow eyebrow-pill">{kicker}</p>}
      <h1>
        <HighlightLast text={title} />
      </h1>
      {lead && <p className="page-lead">{lead}</p>}
    </div>
  </section>
);

export const CtaBand = () => {
  const { site } = useSite();
  const w = wa(site, `Hello ${setting(site, 'brand_short', 'Rivya')}, I would like to discuss a project.`);
  return (
    <section className="cta-wrap" aria-labelledby="cta-title">
      <div className="container">
        <div className="cta-box">
          <div>
            <h2 id="cta-title">{setting(site, 'cta_title', "Let's build something dependable together.")}</h2>
            <p>{setting(site, 'cta_text')}</p>
          </div>
          <div className="btn-row">
            <Link className="btn btn-gradient" to="/contact">
              {setting(site, 'cta_button', 'Start a conversation')} <Icon name="arrow" size={18} />
            </Link>
            {w && (
              <a className="btn btn-glass ext" href={w} rel="noopener noreferrer" target="_blank">
                <Icon name="whatsapp" size={18} /> WhatsApp
              </a>
            )}
          </div>
        </div>
      </div>
    </section>
  );
};

export const Loading = () => (
  <div className="page-loading" role="status">
    Loading…
  </div>
);

export const LoadError = () => (
  <div className="container">
    <div className="prose page-prose">
      <h1>Something went wrong</h1>
      <p>This page could not be loaded. Please check your connection and try again.</p>
    </div>
  </div>
);

/** Server-rendered, escaped HTML from the CMS (Markdown converted on the server). */
export const CmsHtml = ({ html, className = '' }: { html: string | null | undefined; className?: string }) =>
  html ? <div className={className} dangerouslySetInnerHTML={{ __html: html }} /> : null;

export const TickList = ({ items, className = '' }: { items: string[]; className?: string }) =>
  items.length ? (
    <ul className={`tick-list ${className}`}>
      {items.map(i => (
        <li key={i}>{i}</li>
      ))}
    </ul>
  ) : null;

/** "Title | text" lines (used for product benefits) split into title and text. */
export const splitPair = (line: string): [string, string] => {
  const i = line.indexOf('|');
  return i < 0 ? [line.trim(), ''] : [line.slice(0, i).trim(), line.slice(i + 1).trim()];
};

/** Two-digit number: 1 -> "01". */
export const nn = (n: number) => String(n).padStart(2, '0');
