import React, { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { PageHero } from '../components/Blocks';
import { EnquiryForm } from '../components/EnquiryForm';
import { Icon } from '../components/Icon';
import { usePageMeta } from '../components/usePageMeta';
import { setting, telHref, useSite, wa } from '../site-context';

/** Google Maps embeds only: /maps/embed?pb=… or /maps?…&output=embed. */
const MAP_OK = /^https:\/\/(www\.|maps\.)?google\.com\/maps(\/embed\?|\?.*output=embed)/;

export const Contact = () => {
  const { site } = useSite();
  const [params] = useSearchParams();
  const [showMap, setShowMap] = useState(false);
  usePageMeta(site, 'Contact Us', `Contact ${setting(site, 'company_name')} for IT consultancy, software, cloud and support services.`);
  const w = wa(site, `Hello ${setting(site, 'brand_short', 'Rivya')}, I would like to discuss a requirement.`);
  const map = setting(site, 'map_embed_url');
  const mapLink = setting(site, 'map_link');
  return (
    <>
      <PageHero
        title={setting(site, 'contact_title', 'Contact Us')}
        crumbLabel="Contact Us"
        lead={setting(site, 'contact_text', 'Tell us about your requirement. Our team will get back to you promptly.')}
        kicker={setting(site, 'contact_kicker', 'Contact us')}
      />
      <section className="section">
        <div className="container contact-grid">
          <div className="contact-side">
            <h2 className="section-title-sm">Reach us directly</h2>
            <ul className="contact-cards">
              <li>
                <span className="ico-soft ico-soft-lg">
                  <Icon name="pin" size={22} />
                </span>
                <div>
                  <h3>Office</h3>
                  <p>{setting(site, 'address')}</p>
                </div>
              </li>
              <li>
                <span className="ico-soft ico-soft-lg">
                  <Icon name="phone" size={22} />
                </span>
                <div>
                  <h3>Phone</h3>
                  <p>
                    <a href={telHref(setting(site, 'phone'))}>{setting(site, 'phone')}</a>
                  </p>
                </div>
              </li>
              <li>
                <span className="ico-soft ico-soft-lg">
                  <Icon name="mail" size={22} />
                </span>
                <div>
                  <h3>Email</h3>
                  <p>
                    <a href={`mailto:${setting(site, 'email')}`}>{setting(site, 'email')}</a>
                  </p>
                </div>
              </li>
              <li>
                <span className="ico-soft ico-soft-lg">
                  <Icon name="clock" size={22} />
                </span>
                <div>
                  <h3>Business hours</h3>
                  <p>{setting(site, 'business_hours')}</p>
                </div>
              </li>
            </ul>
            <div className="btn-row">
              {w && (
                <a className="btn btn-wa ext" href={w} rel="noopener noreferrer" target="_blank">
                  <Icon name="whatsapp" size={18} /> Chat on WhatsApp
                </a>
              )}
              <a className="btn btn-outline" href={`mailto:${setting(site, 'email')}`}>
                <Icon name="mail" size={18} /> Email us
              </a>
            </div>
          </div>
          <div>
            <EnquiryForm heading="Send us an enquiry" sourcePage="/contact" defaultService={params.get('service') ?? ''} />
          </div>
        </div>
      </section>
      <section className="section section-grey" aria-labelledby="map-title">
        <div className="container">
          <h2 id="map-title" className="section-title-sm">
            Find us
          </h2>
          <div className="map-box">
            {showMap && MAP_OK.test(map) ? (
              <iframe
                src={map}
                title="Map showing our office location"
                loading="lazy"
                referrerPolicy="no-referrer-when-downgrade"
                allowFullScreen
              />
            ) : (
              <div className="map-consent">
                <Icon name="pin" size={32} />
                {MAP_OK.test(map) ? (
                  <>
                    <p>The map is provided by Google Maps. Loading it will share your IP address with Google and may set Google cookies.</p>
                    <button type="button" className="btn btn-primary" onClick={() => setShowMap(true)}>
                      Show map
                    </button>
                  </>
                ) : (
                  <p>{setting(site, 'address')}</p>
                )}
                {mapLink && /^https:\/\//.test(mapLink) && (
                  <a className="text-link ext" href={mapLink} rel="noopener noreferrer" target="_blank">
                    Open in Google Maps
                  </a>
                )}
              </div>
            )}
          </div>
        </div>
      </section>
    </>
  );
};
