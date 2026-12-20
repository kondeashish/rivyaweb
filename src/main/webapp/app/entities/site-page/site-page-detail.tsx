import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './site-page.reducer';

export const SitePageDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const sitePageEntity = useAppSelector(state => state.sitePage.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="sitePageDetailsHeading">Site Page</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{sitePageEntity.id}</dd>
          <dt>
            <span id="title">Title</span>
          </dt>
          <dd>{sitePageEntity.title}</dd>
          <dt>
            <span id="slug">Slug</span>
          </dt>
          <dd>{sitePageEntity.slug}</dd>
          <dt>
            <span id="metaDescription">Meta Description</span>
          </dt>
          <dd>{sitePageEntity.metaDescription}</dd>
          <dt>
            <span id="body">Body</span>
          </dt>
          <dd>{sitePageEntity.body}</dd>
          <dt>
            <span id="kind">Kind</span>
          </dt>
          <dd>{sitePageEntity.kind}</dd>
          <dt>
            <span id="published">Published</span>
          </dt>
          <dd>{sitePageEntity.published ? 'true' : 'false'}</dd>
          <dt>
            <span id="sortOrder">Sort Order</span>
          </dt>
          <dd>{sitePageEntity.sortOrder}</dd>
          <dt>
            <span id="updatedAt">Updated At</span>
          </dt>
          <dd>{sitePageEntity.updatedAt ? <TextFormat value={sitePageEntity.updatedAt} type="date" format={APP_DATE_FORMAT} /> : null}</dd>
        </dl>
        <Button tag={Link} to="/site-page" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/site-page/${sitePageEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default SitePageDetail;
