import dayjs from 'dayjs';

export interface IServiceOffering {
  id?: number;
  title?: string;
  slug?: string;
  summary?: string;
  body?: string | null;
  offerings?: string | null;
  offeringsTitle?: string | null;
  icon?: string | null;
  metaDescription?: string | null;
  sortOrder?: number | null;
  published?: boolean;
  updatedAt?: dayjs.Dayjs | null;
}

export const defaultValue: Readonly<IServiceOffering> = {
  published: false,
};
