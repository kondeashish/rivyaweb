import React from 'react';
import { Link } from 'react-router-dom';
import { api, HomeView } from '../api';
import { CtaBand, Eyebrow, HighlightLast, LoadError, Loading, nn, SectionHead } from '../components/Blocks';
import { Icon } from '../components/Icon';
import { usePageMeta } from '../components/usePageMeta';
import { filled, setting, usePageData, useSite } from '../site-context';

export const HERO_IMAGE = '/content/public-site/img/hero-office.jpg';
export const ABOUT_IMAGE = '/content/public-site/img/about-team.jpg';

export const Home = () => {
  const { site } = useSite();
  const state = usePageData<HomeView>('home', '/', api.home);
  usePageMeta(site, '');
  const stats = [1, 2, 3, 4].filter(n => filled(site, `stat_${n}_value`));
  const serve = [1, 2, 3].filter(n => filled(site, `serve_${n}_title`));

  return (
    <>
      <section className="hero" aria-labelledby="hero-title">
        <img className="hero-bg" src={site?.heroImageUrl || HERO_IMAGE} alt="" width={1920} height={1088} />
        <div className="hero-overlay" aria-hidden="true" />
        <div className="container hero-inner">
          <p className="eyebrow eyebrow-pill hero-anim">{setting(site, 'hero_kicker')}</p>
          <h1 id="hero-title" className="hero-anim">
            <HighlightLast text={setting(site, 'hero_title')} />
          </h1>
          <p className="hero-tagline hero-anim">{setting(site, 'tagline')}</p>
          <p className="hero-lead hero-anim">{setting(site, 'hero_text')}</p>
          <div className="btn-row hero-anim">
            <Link className="btn btn-gradient" to="/contact">
              {setting(site, 'hero_button', 'Talk to an expert')} <Icon name="arrow" size={18} />
            </Link>
            <Link className="btn btn-glass" to="/services">
              {setting(site, 'hero_button_2', 'Explore services')}
            </Link>
          </div>
        </div>
      </section>

      {stats.length > 0 && (
        <section className="stats-wrap" aria-label="Company facts">
          <div className="container">
            <ul className="stats-card">
              {stats.map(n => (
                <li key={n}>
                  <span className="stat-num">{setting(site, `stat_${n}_value`)}</span>
                  <span className="stat-label">{setting(site, `stat_${n}_label`)}</span>
                </li>
              ))}
            </ul>
          </div>
        </section>
      )}

      {state.status === 'loading' && <Loading />}
      {(state.status === 'error' || state.status === 'notfound') && <LoadError />}
      {state.status === 'ok' && (
        <>
          <section className="section" aria-labelledby="intro-title">
            <div className="container split">
              <div className="split-media reveal">
                <img
                  src={ABOUT_IMAGE}
                  alt="Rivya consulting team planning a client project roadmap"
                  width={1536}
                  height={1024}
                  loading="lazy"
                />
                {filled(site, 'since_year') && (
                  <div className="since-badge">
                    <strong>Since {setting(site, 'since_year')}</strong>
                    <span>{setting(site, 'since_text')}</span>
                  </div>
                )}
              </div>
              <div className="reveal">
                <Eyebrow>{setting(site, 'intro_kicker', 'Who we are')}</Eyebrow>
                <h2 id="intro-title" className="section-title">
                  {setting(site, 'intro_title')}
                </h2>
                <p className="lead-text">{setting(site, 'intro_text')}</p>
                {state.data.strengths.length > 0 && (
                  <ul className="mini-grid" aria-label="Our strengths">
                    {state.data.strengths.map(h => (
                      <li key={h.title} className="mini">
                        <span className="ico-soft">
                          <Icon name={h.icon} size={20} />
                        </span>
                        <div>
                          <h3>{h.title}</h3>
                          {h.body && <p>{h.body}</p>}
                        </div>
                      </li>
                    ))}
                  </ul>
                )}
                <Link className="text-link" to="/about">
                  More about Rivya <Icon name="arrow" size={18} />
                </Link>
              </div>
            </div>
          </section>

          <section className="section section-surface" aria-labelledby="svc-title">
            <div className="container">
              <SectionHead
                id="svc-title"
                center
                eyebrow={setting(site, 'services_kicker', 'What we do')}
                title={setting(site, 'services_title', 'Our services')}
                lead={setting(site, 'services_lead')}
              />
              <ul className="svc-grid">
                {state.data.services.map(s => (
                  <li key={s.slug} className="card svc-card reveal">
                    <span className="ico-soft ico-soft-lg">
                      <Icon name={s.icon} size={22} />
                    </span>
                    <h3>
                      <Link to={`/services/${s.slug}`} className="stretched">
                        {s.title}
                      </Link>
                    </h3>
                    <p>{s.summary}</p>
                    <span className="card-more" aria-hidden="true">
                      Learn more <Icon name="arrow" size={16} />
                    </span>
                  </li>
                ))}
                <li className="consult-card reveal">
                  <h3>{setting(site, 'consult_title', 'Not sure where to start?')}</h3>
                  <p>{setting(site, 'consult_text')}</p>
                  <Link className="btn btn-white" to="/contact">
                    {setting(site, 'consult_button', 'Book a consultation')}
                  </Link>
                </li>
              </ul>
            </div>
          </section>

          {state.data.featuredProducts.length > 0 && (
            <section className="section" aria-labelledby="prod-title">
              <div className="container">
                <SectionHead
                  id="prod-title"
                  eyebrow={setting(site, 'products_kicker', 'Our products')}
                  title={setting(site, 'products_title', 'Our products')}
                  lead={setting(site, 'products_lead')}
                >
                  <Link className="text-link" to="/products">
                    View all products <Icon name="arrow" size={18} />
                  </Link>
                </SectionHead>
                <ul className="prod-grid">
                  {state.data.featuredProducts.map(p => (
                    <li key={p.slug} className="card prod-card reveal">
                      <div className="prod-shot">
                        {p.images[0] ? (
                          <img src={p.images[0].url} alt={p.images[0].alt} loading="lazy" width={800} height={504} />
                        ) : (
                          <span className="ico-soft ico-soft-xl">
                            <Icon name={p.icon} size={40} />
                          </span>
                        )}
                      </div>
                      <div className="prod-body">
                        <span className="prod-cat">{p.category}</span>
                        <h3>
                          <Link to={`/products/${p.slug}`} className="stretched">
                            {p.name}
                          </Link>
                        </h3>
                        <p>{p.tagline || p.summary}</p>
                      </div>
                    </li>
                  ))}
                </ul>
              </div>
            </section>
          )}

          {serve.length > 0 && (
            <section className="section section-navy" aria-labelledby="serve-title">
              <div className="container">
                <SectionHead
                  id="serve-title"
                  center
                  light
                  eyebrow={setting(site, 'serve_kicker', 'Who we serve')}
                  title={setting(site, 'serve_title', 'Who we serve')}
                />
                <ul className="serve-grid">
                  {serve.map((n, i) => (
                    <li key={n} className="serve-card reveal">
                      <span className="serve-num">{nn(i + 1)}</span>
                      <h3>{setting(site, `serve_${n}_title`)}</h3>
                      <p>{setting(site, `serve_${n}_text`)}</p>
                    </li>
                  ))}
                </ul>
              </div>
            </section>
          )}
        </>
      )}
      <CtaBand />
    </>
  );
};
