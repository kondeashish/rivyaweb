import dayjs from 'dayjs';

export interface IMediaAsset {
  id?: number;
  title?: string;
  fileContentType?: string;
  file?: string;
  altText?: string | null;
  createdAt?: dayjs.Dayjs | null;
}

export const defaultValue: Readonly<IMediaAsset> = {};
