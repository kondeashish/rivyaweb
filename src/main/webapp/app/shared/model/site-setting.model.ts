import dayjs from 'dayjs';

export interface ISiteSetting {
  id?: number;
  settingKey?: string;
  settingValue?: string | null;
  groupName?: string | null;
  label?: string | null;
  sortOrder?: number | null;
  updatedAt?: dayjs.Dayjs | null;
}

export const defaultValue: Readonly<ISiteSetting> = {};
