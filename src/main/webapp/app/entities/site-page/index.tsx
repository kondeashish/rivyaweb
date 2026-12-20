import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import SitePage from './site-page';
import SitePageDetail from './site-page-detail';
import SitePageUpdate from './site-page-update';
import SitePageDeleteDialog from './site-page-delete-dialog';

const SitePageRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<SitePage />} />
    <Route path="new" element={<SitePageUpdate />} />
    <Route path=":id">
      <Route index element={<SitePageDetail />} />
      <Route path="edit" element={<SitePageUpdate />} />
      <Route path="delete" element={<SitePageDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default SitePageRoutes;
