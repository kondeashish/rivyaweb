import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat, byteSize, openFile } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './media-asset.reducer';

export const MediaAssetDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const mediaAssetEntity = useAppSelector(state => state.mediaAsset.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="mediaAssetDetailsHeading">Media Asset</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{mediaAssetEntity.id}</dd>
          <dt>
            <span id="title">Title</span>
          </dt>
          <dd>{mediaAssetEntity.title}</dd>
          <dt>
            <span id="file">File</span>
          </dt>
          <dd>
            {mediaAssetEntity.file ? (
              <div>
                {mediaAssetEntity.fileContentType ? (
                  <a onClick={openFile(mediaAssetEntity.fileContentType, mediaAssetEntity.file)}>
                    <img src={`data:${mediaAssetEntity.fileContentType};base64,${mediaAssetEntity.file}`} style={{ maxHeight: '30px' }} />
                  </a>
                ) : null}
                <span>
                  {mediaAssetEntity.fileContentType}, {byteSize(mediaAssetEntity.file)}
                </span>
              </div>
            ) : null}
          </dd>
          <dt>
            <span id="altText">Alt Text</span>
          </dt>
          <dd>{mediaAssetEntity.altText}</dd>
          <dt>
            <span id="createdAt">Created At</span>
          </dt>
          <dd>
            {mediaAssetEntity.createdAt ? <TextFormat value={mediaAssetEntity.createdAt} type="date" format={APP_DATE_FORMAT} /> : null}
          </dd>
        </dl>
        <Button tag={Link} to="/media-asset" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/media-asset/${mediaAssetEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default MediaAssetDetail;
