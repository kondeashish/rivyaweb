import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './service-offering.reducer';

export const ServiceOfferingDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const serviceOfferingEntity = useAppSelector(state => state.serviceOffering.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="serviceOfferingDetailsHeading">Service Offering</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{serviceOfferingEntity.id}</dd>
          <dt>
            <span id="title">Title</span>
          </dt>
          <dd>{serviceOfferingEntity.title}</dd>
          <dt>
            <span id="slug">Slug</span>
          </dt>
          <dd>{serviceOfferingEntity.slug}</dd>
          <dt>
            <span id="summary">Summary</span>
          </dt>
          <dd>{serviceOfferingEntity.summary}</dd>
          <dt>
            <span id="body">Body</span>
          </dt>
          <dd>{serviceOfferingEntity.body}</dd>
          <dt>
            <span id="offerings">Offerings</span>
          </dt>
          <dd>{serviceOfferingEntity.offerings}</dd>
          <dt>
            <span id="offeringsTitle">Offerings Title</span>
          </dt>
          <dd>{serviceOfferingEntity.offeringsTitle}</dd>
          <dt>
            <span id="icon">Icon</span>
          </dt>
          <dd>{serviceOfferingEntity.icon}</dd>
          <dt>
            <span id="metaDescription">Meta Description</span>
          </dt>
          <dd>{serviceOfferingEntity.metaDescription}</dd>
          <dt>
            <span id="sortOrder">Sort Order</span>
          </dt>
          <dd>{serviceOfferingEntity.sortOrder}</dd>
          <dt>
            <span id="published">Published</span>
          </dt>
          <dd>{serviceOfferingEntity.published ? 'true' : 'false'}</dd>
          <dt>
            <span id="updatedAt">Updated At</span>
          </dt>
          <dd>
            {serviceOfferingEntity.updatedAt ? (
              <TextFormat value={serviceOfferingEntity.updatedAt} type="date" format={APP_DATE_FORMAT} />
            ) : null}
          </dd>
        </dl>
        <Button tag={Link} to="/service-offering" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/service-offering/${serviceOfferingEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default ServiceOfferingDetail;
