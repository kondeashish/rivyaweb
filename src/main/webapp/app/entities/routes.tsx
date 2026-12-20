import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import SiteSetting from './site-setting';
import ServiceOffering from './service-offering';
import Product from './product';
import ProductImage from './product-image';
import Highlight from './highlight';
import SitePage from './site-page';
import MediaAsset from './media-asset';
import Enquiry from './enquiry';
/* jhipster-needle-add-route-import - JHipster will add routes here */

export default () => {
  return (
    <div>
      <ErrorBoundaryRoutes>
        {/* prettier-ignore */}
        <Route path="site-setting/*" element={<SiteSetting />} />
        <Route path="service-offering/*" element={<ServiceOffering />} />
        <Route path="product/*" element={<Product />} />
        <Route path="product-image/*" element={<ProductImage />} />
        <Route path="highlight/*" element={<Highlight />} />
        <Route path="site-page/*" element={<SitePage />} />
        <Route path="media-asset/*" element={<MediaAsset />} />
        <Route path="enquiry/*" element={<Enquiry />} />
        {/* jhipster-needle-add-route-path - JHipster will add routes here */}
      </ErrorBoundaryRoutes>
    </div>
  );
};
