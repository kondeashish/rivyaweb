import { IProduct } from 'app/shared/model/product.model';

export interface IProductImage {
  id?: number;
  imageContentType?: string;
  image?: string;
  altText?: string;
  sortOrder?: number | null;
  product?: IProduct;
}

export const defaultValue: Readonly<IProductImage> = {};
