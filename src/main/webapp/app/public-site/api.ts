/** Types and calls for the public website API (/api/public/**). */

export interface NavItem {
  slug: string;
  title: string;
}
export interface ImageView {
  url: string;
  alt: string;
}
export interface HighlightView {
  title: string;
  body: string;
  icon: string;
}
export interface SiteInfo {
  settings: Record<string, string>;
  services: NavItem[];
  products: NavItem[];
  lastUpdated: string;
  heroImageUrl: string | null;
  ogImageUrl: string;
}
export interface ServiceView {
  slug: string;
  title: string;
  summary: string;
  icon: string;
  bodyHtml: string | null;
  offerings: string[];
  offeringsTitle: string;
  metaDescription: string;
}
export interface ProductView {
  id: number;
  slug: string;
  name: string;
  tagline: string;
  category: string;
  summary: string;
  icon: string;
  bodyHtml: string | null;
  features: string[];
  benefits: string[];
  images: ImageView[];
  metaDescription: string;
}
export interface PageView {
  slug: string;
  title: string;
  metaDescription: string;
  bodyHtml: string;
  kind: string;
  updatedAt: string;
}
export interface HomeView {
  strengths: HighlightView[];
  services: ServiceView[];
  featuredProducts: ProductView[];
}
export interface AboutView {
  strengths: HighlightView[];
  values: HighlightView[];
  whys: HighlightView[];
}
export interface SearchResult {
  type: string;
  title: string;
  url: string;
  text: string;
}
export interface SitemapView {
  services: NavItem[];
  products: NavItem[];
  pages: NavItem[];
}
export interface EnquiryPayload {
  name: string;
  company: string;
  email: string;
  mobile: string;
  serviceRequired: string;
  message: string;
  consent: boolean;
  productId?: number;
  sourcePage: string;
  token: string;
  website: string;
}
export interface EnquiryResponse {
  ok: boolean;
  message: string;
  errors: Record<string, string>;
}

export class NotFoundError extends Error {}

const BASE = '/api/public';

export async function getJson<T>(path: string): Promise<T> {
  const res = await fetch(BASE + path, { headers: { Accept: 'application/json' }, credentials: 'omit' });
  if (res.status === 404) {
    throw new NotFoundError(path);
  }
  if (!res.ok) {
    throw new Error(`Request failed: ${res.status}`);
  }
  return (await res.json()) as T;
}

export const api = {
  site: () => getJson<SiteInfo>('/site'),
  home: () => getJson<HomeView>('/home'),
  about: () => getJson<AboutView>('/about'),
  services: () => getJson<ServiceView[]>('/services'),
  service: (slug: string) => getJson<ServiceView>(`/services/${encodeURIComponent(slug)}`),
  products: () => getJson<ProductView[]>('/products'),
  product: (slug: string) => getJson<ProductView>(`/products/${encodeURIComponent(slug)}`),
  page: (slug: string) => getJson<PageView>(`/pages/${encodeURIComponent(slug)}`),
  sitemap: () => getJson<SitemapView>('/sitemap'),
  search: (q: string) => getJson<SearchResult[]>(`/search?q=${encodeURIComponent(q)}`),
  formToken: () => getJson<{ token: string }>('/form-token'),
  async sendEnquiry(payload: EnquiryPayload): Promise<{ status: number; body: EnquiryResponse }> {
    const res = await fetch(`${BASE}/enquiries`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
      credentials: 'omit',
      body: JSON.stringify(payload),
    });
    let body: EnquiryResponse;
    try {
      body = (await res.json()) as EnquiryResponse;
    } catch {
      body = { ok: false, message: 'Your enquiry could not be sent. Please try again or email us directly.', errors: {} };
    }
    return { status: res.status, body };
  },
};
