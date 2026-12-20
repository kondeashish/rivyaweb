import dayjs from 'dayjs';
import { PageKind } from 'app/shared/model/enumerations/page-kind.model';

export interface ISitePage {
  id?: number;
  title?: string;
  slug?: string;
  metaDescription?: string | null;
  body?: string | null;
  kind?: keyof typeof PageKind;
  published?: boolean;
  sortOrder?: number | null;
  updatedAt?: dayjs.Dayjs | null;
}

export const defaultValue: Readonly<ISitePage> = {
  published: false,
};
