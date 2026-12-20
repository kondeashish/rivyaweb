import React from 'react';
import { AboutView, api } from '../api';
import { CtaBand, Eyebrow, LoadError, Loading, nn, PageHero, SectionHead } from '../components/Blocks';
import { Icon } from '../components/Icon';
import { usePageMeta } from '../components/usePageMeta';
import { filled, setting, usePageData, useSite } from '../site-context';
import { ABOUT_IMAGE } from './Home';

export const About = () => {
  const { site } = useSite();
  const state = usePageData<AboutView>('about', '/about', api.about);
  usePageMeta(site, 'About Us', setting(site, 'about_lead', setting(site, 'about_intro')).slice(0, 160));

  return (
    <>
      <PageHero
        title={setting(site, 'about_title', 'About Us')}
        crumbLabel="About Us"
        lead={setting(site, 'about_lead', setting(site, 'tagline'))}
        kicker={setting(site, 'about_kicker', 'About us')}
      />

      <section className="section" aria-labelledby="story-title">
        <div className="container split">
          <div className="reveal">
            <Eyebrow>{setting(site, 'about_story_kicker', 'Our story')}</Eyebrow>
            <h2 id="story-title" className="section-title">
              {setting(site, 'about_story_title', 'Who we are')}
            </h2>
            <div className="prose-lite">
              <p className="lead-text">{setting(site, 'about_intro')}</p>
              {filled(site, 'about_background') && <p>{setting(site, 'about_background')}</p>}
            </div>
          </div>
          <div className="split-media reveal">
            <img src={ABOUT_IMAGE} alt="Rivya leadership team in a planning session" width={1536} height={1024} loading="lazy" />
            {filled(site, 'since_year') && (
              <div className="since-badge since-badge-left">
                <strong>Since {setting(site, 'since_year')}</strong>
                <span>{setting(site, 'since_text')}</span>
              </div>
            )}
          </div>
        </div>
      </section>

      <section className="section section-surface" aria-label="Vision and mission">
        <div className="container vm-grid">
          <article className="vm-card reveal">
            <span className="ico-soft ico-soft-lg">
              <Icon name="eye" size={22} />
            </span>
            <h2>Our Vision</h2>
            <p>{setting(site, 'vision')}</p>
          </article>
          <article className="vm-card vm-card-dark reveal">
            <span className="ico-soft ico-soft-lg ico-soft-dark">
              <Icon name="target" size={22} />
            </span>
            <h2>Our Mission</h2>
            <p>{setting(site, 'mission')}</p>
          </article>
        </div>
      </section>

      {state.status === 'loading' && <Loading />}
      {(state.status === 'error' || state.status === 'notfound') && <LoadError />}
      {state.status === 'ok' && (
        <>
          {state.data.values.length > 0 && (
            <section className="section" aria-labelledby="values-title">
              <div className="container">
                <SectionHead
                  id="values-title"
                  center
                  eyebrow={setting(site, 'values_kicker', 'Core values')}
                  title={setting(site, 'values_title', 'Core values')}
                  lead={setting(site, 'values_lead')}
                />
                <ul className="value-grid">
                  {state.data.values.map((v, i) => (
                    <li key={v.title} className="card value-card reveal">
                      <span className="value-num">{nn(i + 1)}</span>
                      <h3>{v.title}</h3>
                      {v.body && <p>{v.body}</p>}
                    </li>
                  ))}
                </ul>
              </div>
            </section>
          )}
          {state.data.whys.length > 0 && (
            <section className="section section-navy" aria-labelledby="why-title">
              <div className="container">
                <SectionHead
                  id="why-title"
                  center
                  light
                  eyebrow={setting(site, 'why_kicker', 'Why choose Rivya')}
                  title={setting(site, 'why_title', `Why choose ${setting(site, 'brand_short', 'Rivya')}`)}
                />
                <ul className="why-grid">
                  {state.data.whys.map(w => (
                    <li key={w.title} className="why reveal">
                      <span className="ico-soft ico-soft-dark">
                        <Icon name={w.icon} size={20} />
                      </span>
                      <div>
                        <h3>{w.title}</h3>
                        {w.body && <p>{w.body}</p>}
                      </div>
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
