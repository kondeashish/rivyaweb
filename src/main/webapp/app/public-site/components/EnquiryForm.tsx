import React, { useEffect, useRef, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api } from '../api';
import { Icon } from './Icon';
import { setting, useSite } from '../site-context';

interface Props {
  heading?: string;
  sourcePage: string;
  defaultService?: string;
  productId?: number;
}

type Fields = { name: string; company: string; email: string; mobile: string; serviceRequired: string; message: string; consent: boolean };

const EMAIL = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/;
const MOBILE = /^[6-9][0-9]{9}$/;
const NAME = /^[A-Za-z .']+$/;

const validate = (f: Fields): Record<string, string> => {
  const e: Record<string, string> = {};
  const name = f.name.trim();
  if (!name) e.name = 'Enter your name.';
  else if (name.length < 2) e.name = 'Name must be at least 2 characters.';
  else if (!NAME.test(name)) e.name = "Name can contain only letters, spaces, . and '";
  if (!f.company.trim()) e.company = 'Enter your company name.';
  if (!EMAIL.test(f.email.trim())) e.email = 'Enter a valid email address, like name@example.com.';
  if (!f.mobile.trim()) e.mobile = 'Enter your mobile number.';
  else if (!MOBILE.test(f.mobile.trim())) e.mobile = 'Enter a valid 10-digit mobile number starting with 6, 7, 8 or 9.';
  if (!f.serviceRequired) e.serviceRequired = 'Please select a service or product.';
  if (!f.message.trim()) e.message = 'Tell us briefly about your requirement.';
  if (!f.consent) e.consent = 'Please tick this box to agree before sending.';
  return e;
};

export const EnquiryForm = ({ heading, sourcePage, defaultService = '', productId }: Props) => {
  const { site } = useSite();
  const navigate = useNavigate();
  const [f, setF] = useState<Fields>({
    name: '',
    company: '',
    email: '',
    mobile: '',
    serviceRequired: defaultService,
    message: '',
    consent: false,
  });
  const [errors, setErrors] = useState<Record<string, string>>({});
  const [status, setStatus] = useState('');
  const [sending, setSending] = useState(false);
  const [token, setToken] = useState('');
  const [honeypot, setHoneypot] = useState('');
  const statusRef = useRef<HTMLDivElement>(null);
  const formRef = useRef<HTMLFormElement>(null);

  useEffect(() => {
    api
      .formToken()
      .then(t => setToken(t.token))
      .catch(() => setToken(''));
  }, []);
  useEffect(() => setF(prev => ({ ...prev, serviceRequired: defaultService })), [defaultService]);

  const set = (k: keyof Fields) => (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    const v = k === 'consent' ? (e.target as HTMLInputElement).checked : e.target.value;
    setF(prev => ({ ...prev, [k]: v }));
    if (errors[k]) setErrors(prev => ({ ...prev, [k]: '' }));
  };

  const focusFirstError = (errs: Record<string, string>) => {
    const first = Object.keys(errs).find(k => errs[k]);
    if (first) formRef.current?.querySelector<HTMLElement>(`#enq-${first}`)?.focus();
  };

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const errs = validate(f);
    setErrors(errs);
    if (Object.keys(errs).length) {
      setStatus('Please correct the highlighted fields.');
      focusFirstError(errs);
      return;
    }
    setSending(true);
    setStatus('');
    try {
      const { status: code, body } = await api.sendEnquiry({ ...f, productId, sourcePage, token, website: honeypot });
      if (code === 201 && body.ok) {
        navigate('/thank-you');
        return;
      }
      setErrors(body.errors || {});
      setStatus(body.message || 'Your enquiry could not be sent. Please try again.');
      if (body.errors && Object.keys(body.errors).length) focusFirstError(body.errors);
      else statusRef.current?.focus();
      api
        .formToken()
        .then(t => setToken(t.token))
        .catch(() => undefined);
    } catch {
      setStatus('Your enquiry could not be sent. Please check your connection, or email us directly.');
      statusRef.current?.focus();
    } finally {
      setSending(false);
    }
  };

  const err = (k: string) =>
    errors[k] ? (
      <span id={`enq-${k}-error`} className="field-error">
        {errors[k]}
      </span>
    ) : null;
  const describe = (k: string) => (errors[k] ? `enq-${k}-error` : undefined);

  return (
    <form ref={formRef} className="form-card" onSubmit={onSubmit} noValidate>
      {heading && <h2 className="form-title">{heading}</h2>}
      <div ref={statusRef} className={`form-status${status ? ' is-error' : ''}`} role="alert" tabIndex={-1}>
        {status}
      </div>
      <div className="hp" aria-hidden="true">
        <label htmlFor="enq-website">Leave this field empty</label>
        <input
          id="enq-website"
          name="website"
          type="text"
          tabIndex={-1}
          autoComplete="off"
          value={honeypot}
          onChange={e => setHoneypot(e.target.value)}
        />
      </div>
      <div className="form-grid">
        <div className="field">
          <label htmlFor="enq-name">
            Name{' '}
            <span className="req" aria-hidden="true">
              *
            </span>
          </label>
          <input
            id="enq-name"
            type="text"
            required
            maxLength={100}
            autoComplete="name"
            value={f.name}
            onChange={set('name')}
            aria-invalid={!!errors.name || undefined}
            aria-describedby={describe('name')}
          />
          {err('name')}
        </div>
        <div className="field">
          <label htmlFor="enq-company">
            Company{' '}
            <span className="req" aria-hidden="true">
              *
            </span>
          </label>
          <input
            id="enq-company"
            type="text"
            required
            maxLength={150}
            autoComplete="organization"
            value={f.company}
            onChange={set('company')}
            aria-invalid={!!errors.company || undefined}
            aria-describedby={describe('company')}
          />
          {err('company')}
        </div>
        <div className="field">
          <label htmlFor="enq-email">
            Email{' '}
            <span className="req" aria-hidden="true">
              *
            </span>
          </label>
          <input
            id="enq-email"
            type="email"
            required
            maxLength={190}
            autoComplete="email"
            value={f.email}
            onChange={set('email')}
            aria-invalid={!!errors.email || undefined}
            aria-describedby={describe('email')}
          />
          {err('email')}
        </div>
        <div className="field">
          <label htmlFor="enq-mobile">
            Mobile{' '}
            <span className="req" aria-hidden="true">
              *
            </span>
          </label>
          <input
            id="enq-mobile"
            type="tel"
            inputMode="numeric"
            required
            maxLength={10}
            autoComplete="tel-national"
            placeholder="10-digit mobile number"
            value={f.mobile}
            onChange={e => {
              const v = e.target.value.replace(/\D/g, '').slice(0, 10);
              setF(prev => ({ ...prev, mobile: v }));
              if (errors.mobile) setErrors(prev => ({ ...prev, mobile: '' }));
            }}
            aria-invalid={!!errors.mobile || undefined}
            aria-describedby={describe('mobile')}
          />
          {err('mobile')}
        </div>
        <div className="field field-full">
          <label htmlFor="enq-serviceRequired">
            Service required{' '}
            <span className="req" aria-hidden="true">
              *
            </span>
          </label>
          <select
            id="enq-serviceRequired"
            required
            value={f.serviceRequired}
            onChange={set('serviceRequired')}
            aria-invalid={!!errors.serviceRequired || undefined}
            aria-describedby={describe('serviceRequired')}
          >
            <option value="">Select a service or product</option>
            <optgroup label="Services">
              {(site?.services ?? []).map(s => (
                <option key={s.slug} value={s.title}>
                  {s.title}
                </option>
              ))}
            </optgroup>
            <optgroup label="Products">
              {(site?.products ?? []).map(p => (
                <option key={p.slug} value={`Product: ${p.title}`}>
                  {p.title}
                </option>
              ))}
            </optgroup>
            <option value="Other">Other</option>
          </select>
          {err('serviceRequired')}
        </div>
        <div className="field field-full">
          <label htmlFor="enq-message">
            Message{' '}
            <span className="req" aria-hidden="true">
              *
            </span>
          </label>
          <textarea
            id="enq-message"
            required
            maxLength={2000}
            rows={5}
            value={f.message}
            onChange={set('message')}
            aria-invalid={!!errors.message || undefined}
            aria-describedby={describe('message')}
          />
          {err('message')}
        </div>
        <div className="field field-full">
          <div className="check">
            <input
              id="enq-consent"
              type="checkbox"
              checked={f.consent}
              onChange={set('consent')}
              aria-invalid={!!errors.consent || undefined}
              aria-describedby={describe('consent')}
            />
            <label htmlFor="enq-consent">
              I agree that {setting(site, 'company_name', 'Rivya Info Solutions LLP')} may store and use these details to respond to my
              enquiry, as described in the <Link to="/privacy-policy">Privacy Policy</Link>.{' '}
              <span className="req" aria-hidden="true">
                *
              </span>
            </label>
          </div>
          {err('consent')}
        </div>
        <p className="form-note field-full">
          Fields marked * are required. You can withdraw consent at any time by writing to {setting(site, 'grievance_email')}.
        </p>
        <div className="field-full">
          <button type="submit" className="btn btn-primary" disabled={sending}>
            {sending ? 'Sending…' : 'Send enquiry'} {!sending && <Icon name="arrow" size={18} />}
          </button>
        </div>
      </div>
    </form>
  );
};
