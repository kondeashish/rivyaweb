/**
 * First URL segments handled by the JHipster CMS. Everything else is the public website.
 * Keep in sync with PublicRoutes.CMS_SEGMENTS (Java).
 */
export const CMS_SEGMENTS = [
  'cms',
  'login',
  'logout',
  'account',
  'admin',
  'register',
  'docs',
  'error',
  'accessdenied',
  'site-setting',
  'service-offering',
  'product',
  'product-image',
  'highlight',
  'site-page',
  'media-asset',
  'enquiry',
];

export const isCmsPath = (pathname: string): boolean => {
  const first = pathname.replace(/^\/+/, '').split('/')[0];
  return CMS_SEGMENTS.includes(first);
};
