import { HighlightGroup } from 'app/shared/model/enumerations/highlight-group.model';

export interface IHighlight {
  id?: number;
  groupName?: keyof typeof HighlightGroup;
  title?: string;
  body?: string | null;
  icon?: string | null;
  sortOrder?: number | null;
  published?: boolean;
}

export const defaultValue: Readonly<IHighlight> = {
  published: false,
};
