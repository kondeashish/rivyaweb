import dayjs from 'dayjs';
import { IProduct } from 'app/shared/model/product.model';
import { EnquiryStatus } from 'app/shared/model/enumerations/enquiry-status.model';

export interface IEnquiry {
  id?: number;
  name?: string;
  company?: string | null;
  email?: string;
  mobile?: string;
  serviceRequired?: string | null;
  message?: string;
  sourcePage?: string | null;
  consentAt?: dayjs.Dayjs;
  ipHash?: string | null;
  status?: keyof typeof EnquiryStatus;
  notes?: string | null;
  emailSent?: boolean | null;
  createdAt?: dayjs.Dayjs;
  product?: IProduct | null;
}

export const defaultValue: Readonly<IEnquiry> = {
  emailSent: false,
};
