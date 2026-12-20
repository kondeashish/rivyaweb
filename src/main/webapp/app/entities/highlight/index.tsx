import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Highlight from './highlight';
import HighlightDetail from './highlight-detail';
import HighlightUpdate from './highlight-update';
import HighlightDeleteDialog from './highlight-delete-dialog';

const HighlightRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<Highlight />} />
    <Route path="new" element={<HighlightUpdate />} />
    <Route path=":id">
      <Route index element={<HighlightDetail />} />
      <Route path="edit" element={<HighlightUpdate />} />
      <Route path="delete" element={<HighlightDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default HighlightRoutes;
