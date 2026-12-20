import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import MediaAsset from './media-asset';
import MediaAssetDetail from './media-asset-detail';
import MediaAssetUpdate from './media-asset-update';
import MediaAssetDeleteDialog from './media-asset-delete-dialog';

const MediaAssetRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<MediaAsset />} />
    <Route path="new" element={<MediaAssetUpdate />} />
    <Route path=":id">
      <Route index element={<MediaAssetDetail />} />
      <Route path="edit" element={<MediaAssetUpdate />} />
      <Route path="delete" element={<MediaAssetDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default MediaAssetRoutes;
