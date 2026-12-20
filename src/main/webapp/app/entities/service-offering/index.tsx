import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import ServiceOffering from './service-offering';
import ServiceOfferingDetail from './service-offering-detail';
import ServiceOfferingUpdate from './service-offering-update';
import ServiceOfferingDeleteDialog from './service-offering-delete-dialog';

const ServiceOfferingRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<ServiceOffering />} />
    <Route path="new" element={<ServiceOfferingUpdate />} />
    <Route path=":id">
      <Route index element={<ServiceOfferingDetail />} />
      <Route path="edit" element={<ServiceOfferingUpdate />} />
      <Route path="delete" element={<ServiceOfferingDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ServiceOfferingRoutes;
