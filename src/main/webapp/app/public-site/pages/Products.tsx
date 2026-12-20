import React from 'react';
import { Link, useParams } from 'react-router-dom';
import { api, ProductView } from '../api';
import { CmsHtml, CtaBand, Eyebrow, LoadError, Loading, PageHero, splitPair, TickList } from '../components/Blocks';
import { EnquiryForm } from '../components/EnquiryForm';
import { Icon } from '../components/Icon';
import { usePageMeta } from '../components/usePageMeta';
import { setting, usePageData, useSite, wa } from '../site-context';
import { NotFound } from './Misc';

const Shot = ({ p, eager = false }: { p: ProductView; eager?: boolean }) => (
  <div className="prod-shot">
    {p.images[0] ? (
      <img src={p.images[0].url} alt={p.images[0].alt} loading={eager ? 'eager' : 'lazy'} width={1600} height={1008} />
    ) : (
      <span className="ico-soft ico-soft-xl">
        <Icon name={p.icon} size={44} />
      </span>
    )}
  </div>
);

export const Products = () => {
  const { site } = useSite();
  const state = usePageData<ProductView[]>('products', '/products', api.products);
  usePageMeta(site, 'Products', setting(site, 'products_page_lead', 'Software products and technology solutions.'));
  return (
    <>
      <PageHero
        title={setting(site, 'products_page_title', 'Products')}
        crumbLabel="Products"
        lead={setting(site, 'products_page_lead')}
        kicker={setting(site, 'products_page_kicker', 'Our products')}
      />
      <section className="section">
        <div className="container">
          {state.status === 'loading' && <Loading />}
          {state.status === 'error' && <LoadError />}
          {state.status === 'ok' && state.data.length === 0 && (
            <p className="empty-note">
              Product information will be published here soon. Please <Link to="/contact">contact us</Link> to discuss your requirement.
            </p>
          )}
          {state.status === 'ok' && state.data.length > 0 && (
            <ul className="prod-list">
              {state.data.map((p, i) => (
                <li key={p.slug} className={`prod-row reveal${i % 2 ? ' prod-row-flip' : ''}`}>
                  <Shot p={p} />
                  <div className="prod-row-body">
                    <Eyebrow>{p.category}</Eyebrow>
                    <h2>
                      <Link to={`/products/${p.slug}`}>{p.name}</Link>
                    </h2>
                    <p className="prod-tagline">{p.tagline}</p>
                    <p>{p.summary}</p>
                    <TickList items={p.features.slice(0, 4)} className="tick-grid" />
                    <div className="btn-row">
                      <Link className="btn btn-gradient" to={`/products/${p.slug}`}>
                        View details<span className="visually-hidden"> of {p.name}</span>
                      </Link>
                      <Link className="btn btn-outline" to={`/products/${p.slug}#enquire`}>
                        Request a demo<span className="visually-hidden"> of {p.name}</span>
                      </Link>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </div>
      </section>
      <CtaBand />
    </>
  );
};

export const ProductDetail = () => {
  const { slug = '' } = useParams();
  const { site } = useSite();
  const state = usePageData<ProductView>('product', `/products/${slug}`, () => api.product(slug), [slug]);
  usePageMeta(
    site,
    state.status === 'ok' ? state.data.name : state.status === 'notfound' ? 'Page not found' : '',
    state.status === 'ok' ? state.data.metaDescription : undefined,
    state.status === 'notfound',
  );
  if (state.status === 'notfound') return <NotFound />;
  if (state.status === 'error') return <LoadError />;
  if (state.status === 'loading') return <Loading />;
  const p = state.data;
  const w = wa(site, `Hello, I am interested in ${p.name}.`);
  const share = typeof window !== 'undefined' ? `${window.location.origin}/products/${p.slug}` : '';
  const benefits = p.benefits.map(splitPair);
  const scrollToForm = (e: React.MouseEvent) => {
    e.preventDefault();
    document.getElementById('enquire')?.scrollIntoView({ behavior: 'smooth' });
    document.getElementById('enq-name')?.focus({ preventScroll: true });
  };
  return (
    <>
      <section className="prod-hero">
        <div className="container prod-hero-inner">
          <div>
            <nav className="breadcrumb breadcrumb-dark" aria-label="Breadcrumb">
              <ol>
                <li>
                  <Link to="/">Home</Link>
                </li>
                <li>
                  <Link to="/products">Products</Link>
                </li>
                <li aria-current="page">{p.name}</li>
              </ol>
            </nav>
            <Eyebrow>{p.category}</Eyebrow>
            <h1>{p.name}</h1>
            <p className="prod-tagline-lg">{p.tagline}</p>
            <p className="lead-text">{p.summary}</p>
            <div className="btn-row">
              <a className="btn btn-gradient" href="#enquire" onClick={scrollToForm}>
                Request a demo <Icon name="arrow" size={18} />
              </a>
              {w && (
                <a className="btn btn-outline ext" href={w} rel="noopener noreferrer" target="_blank">
                  <Icon name="whatsapp" size={18} /> WhatsApp
                </a>
              )}
            </div>
          </div>
          {p.images[0] && <Shot p={p} eager />}
        </div>
      </section>

      <section className="section" aria-label={`${p.name} details`}>
        <div className="container detail-grid detail-grid-wide">
          {p.features.length > 0 && (
            <section className="feat-card" aria-labelledby="feat-title">
              <h2 id="feat-title">Key features</h2>
              <TickList items={p.features} className="tick-grid" />
            </section>
          )}
          {p.bodyHtml && <CmsHtml html={p.bodyHtml} className="ideal-card prose" />}
        </div>
        {benefits.length > 0 && (
          <div className="container">
            <h2 className="section-title-sm">Benefits</h2>
            <ul className="benefit-grid">
              {benefits.map(([t, d]) => (
                <li key={t} className="card benefit reveal">
                  <span className="ico-soft">
                    <Icon name="check" size={20} />
                  </span>
                  <h3>{t}</h3>
                  {d && <p>{d}</p>}
                </li>
              ))}
            </ul>
            <p className="share">
              Share:{' '}
              <a
                className="ext"
                rel="noopener noreferrer"
                target="_blank"
                href={`https://www.linkedin.com/sharing/share-offsite/?url=${encodeURIComponent(share)}`}
              >
                LinkedIn
              </a>
              <a
                className="ext"
                rel="noopener noreferrer"
                target="_blank"
                href={`https://wa.me/?text=${encodeURIComponent(`${p.name} – ${share}`)}`}
              >
                WhatsApp
              </a>
              <a href={`mailto:?subject=${encodeURIComponent(p.name)}&body=${encodeURIComponent(share)}`}>Email</a>
            </p>
          </div>
        )}
      </section>

      <section id="enquire" className="section section-surface" aria-labelledby="enq-title">
        <div className="container enquire-grid">
          <div>
            <Eyebrow>Product enquiry</Eyebrow>
            <h2 id="enq-title" className="section-title">
              Interested in {p.name}?
            </h2>
            <p className="lead-text">{setting(site, 'product_enquiry_text', 'Request a live demo, pricing or a tailored proposal.')}</p>
          </div>
          <EnquiryForm sourcePage={`/products/${p.slug}`} defaultService={`Product: ${p.name}`} productId={p.id} />
        </div>
      </section>
    </>
  );
};
