import siteSetting from 'app/entities/site-setting/site-setting.reducer';
import serviceOffering from 'app/entities/service-offering/service-offering.reducer';
import product from 'app/entities/product/product.reducer';
import productImage from 'app/entities/product-image/product-image.reducer';
import highlight from 'app/entities/highlight/highlight.reducer';
import sitePage from 'app/entities/site-page/site-page.reducer';
import mediaAsset from 'app/entities/media-asset/media-asset.reducer';
import enquiry from 'app/entities/enquiry/enquiry.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  siteSetting,
  serviceOffering,
  product,
  productImage,
  highlight,
  sitePage,
  mediaAsset,
  enquiry,
  /* jhipster-needle-add-reducer-combine - JHipster will add reducer here */
};

export default entitiesReducers;
