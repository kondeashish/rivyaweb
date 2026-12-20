import dayjs from 'dayjs';

export interface IProduct {
  id?: number;
  name?: string;
  slug?: string;
  tagline?: string | null;
  category?: string | null;
  summary?: string;
  body?: string | null;
  features?: string | null;
  benefits?: string | null;
  icon?: string | null;
  metaDescription?: string | null;
  featured?: boolean;
  published?: boolean;
  sampleContent?: boolean;
  sortOrder?: number | null;
  updatedAt?: dayjs.Dayjs | null;
}

export const defaultValue: Readonly<IProduct> = {
  featured: false,
  published: false,
  sampleContent: false,
};
