import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Enquiry from './enquiry';
import EnquiryDetail from './enquiry-detail';
import EnquiryUpdate from './enquiry-update';
import EnquiryDeleteDialog from './enquiry-delete-dialog';

const EnquiryRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<Enquiry />} />
    <Route path="new" element={<EnquiryUpdate />} />
    <Route path=":id">
      <Route index element={<EnquiryDetail />} />
      <Route path="edit" element={<EnquiryUpdate />} />
      <Route path="delete" element={<EnquiryDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default EnquiryRoutes;
