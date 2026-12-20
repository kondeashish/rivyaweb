import React from 'react';
import { Link, useParams } from 'react-router-dom';
import { api, ServiceView } from '../api';
import { CmsHtml, CtaBand, LoadError, Loading, nn, PageHero, SectionHead, TickList } from '../components/Blocks';
import { Icon } from '../components/Icon';
import { usePageMeta } from '../components/usePageMeta';
import { filled, setting, usePageData, useSite, wa } from '../site-context';
import { NotFound } from './Misc';

const enquireHref = (title: string) => `/contact?service=${encodeURIComponent(title)}`;

export const Services = () => {
  const { site } = useSite();
  const state = usePageData<ServiceView[]>('services', '/services', api.services);
  usePageMeta(
    site,
    'Services',
    setting(site, 'services_page_lead', 'IT consultancy, software development, cloud, ITeS and support services.'),
  );
  const steps = [1, 2, 3, 4].filter(n => filled(site, `process_${n}_title`));

  return (
    <>
      <PageHero
        title={setting(site, 'services_page_title', 'Services')}
        crumbLabel="Services"
        lead={setting(site, 'services_page_lead')}
        kicker={setting(site, 'services_page_kicker', 'Our services')}
      />
      <section className="section">
        <div className="container">
          {state.status === 'loading' && <Loading />}
          {state.status === 'error' && <LoadError />}
          {state.status === 'ok' && (
            <ol className="svc-blocks">
              {state.data.map((s, i) => (
                <li key={s.slug} id={s.slug} className="svc-block reveal">
                  <div className="svc-block-main">
                    <div className="svc-block-head">
                      <span className="ico-soft ico-soft-lg">
                        <Icon name={s.icon} size={22} />
                      </span>
                      <span className="svc-num">{nn(i + 1)}</span>
                    </div>
                    <h2>
                      <Link to={`/services/${s.slug}`}>{s.title}</Link>
                    </h2>
                    {s.bodyHtml ? <CmsHtml html={s.bodyHtml} className="svc-block-text" /> : <p className="svc-block-text">{s.summary}</p>}
                    <Link className="text-link" to={enquireHref(s.title)}>
                      Enquire about this service<span className="visually-hidden">: {s.title}</span> <Icon name="arrow" size={18} />
                    </Link>
                  </div>
                  {s.offerings.length > 0 && (
                    <div className="svc-block-list">
                      <TickList items={s.offerings} />
                    </div>
                  )}
                </li>
              ))}
            </ol>
          )}
        </div>
      </section>

      {steps.length > 0 && (
        <section className="section section-surface" aria-labelledby="process-title">
          <div className="container">
            <SectionHead
              id="process-title"
              center
              eyebrow={setting(site, 'process_kicker', 'How we work')}
              title={setting(site, 'process_title', 'How we work')}
            />
            <ol className="process">
              {steps.map((n, i) => (
                <li key={n} className="process-step reveal">
                  <span className="process-num">{i + 1}</span>
                  <h3>{setting(site, `process_${n}_title`)}</h3>
                  <p>{setting(site, `process_${n}_text`)}</p>
                </li>
              ))}
            </ol>
          </div>
        </section>
      )}
      <CtaBand />
    </>
  );
};

export const ServiceDetail = () => {
  const { slug = '' } = useParams();
  const { site } = useSite();
  const state = usePageData<ServiceView>('service', `/services/${slug}`, () => api.service(slug), [slug]);
  const others = (site?.services ?? []).filter(x => x.slug !== slug);
  usePageMeta(
    site,
    state.status === 'ok' ? state.data.title : state.status === 'notfound' ? 'Page not found' : '',
    state.status === 'ok' ? state.data.metaDescription : undefined,
    state.status === 'notfound',
  );
  if (state.status === 'notfound') return <NotFound />;
  if (state.status === 'error') return <LoadError />;
  if (state.status === 'loading') return <Loading />;
  const s = state.data;
  const w = wa(site, `Hello, I am interested in ${s.title}.`);
  return (
    <>
      <PageHero
        title={s.title}
        lead={s.summary}
        kicker={setting(site, 'services_page_kicker', 'Our services')}
        crumbs={[['Services', '/services']]}
      />
      <section className="section">
        <div className="container detail-grid">
          <div className="prose">
            <CmsHtml html={s.bodyHtml} className="lead-html" />
            {s.offerings.length > 0 && (
              <>
                <h2>{s.offeringsTitle || 'What we offer'}</h2>
                <TickList items={s.offerings} className="tick-grid" />
              </>
            )}
          </div>
          <aside className="side-card" aria-labelledby="side-title">
            <span className="ico-soft ico-soft-lg">
              <Icon name={s.icon} size={24} />
            </span>
            <h2 id="side-title">Discuss your requirement</h2>
            <p>Talk to our team about {s.title} for your organisation.</p>
            <Link className="btn btn-gradient btn-block" to={enquireHref(s.title)}>
              Enquire about this service
            </Link>
            {w && (
              <a className="btn btn-outline btn-block ext" href={w} rel="noopener noreferrer" target="_blank">
                <Icon name="whatsapp" size={18} /> WhatsApp
              </a>
            )}
          </aside>
        </div>
      </section>
      {others.length > 0 && (
        <section className="section section-surface" aria-labelledby="others-title">
          <div className="container">
            <h2 id="others-title" className="section-title-sm">
              Other services
            </h2>
            <ul className="svc-grid">
              {others.map(o => (
                <li key={o.slug} className="card svc-card">
                  <h3>
                    <Link to={`/services/${o.slug}`} className="stretched">
                      {o.title}
                    </Link>
                  </h3>
                  <span className="card-more" aria-hidden="true">
                    Learn more <Icon name="arrow" size={16} />
                  </span>
                </li>
              ))}
            </ul>
          </div>
        </section>
      )}
      <CtaBand />
    </>
  );
};
