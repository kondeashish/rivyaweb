import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './enquiry.reducer';

export const EnquiryDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const enquiryEntity = useAppSelector(state => state.enquiry.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="enquiryDetailsHeading">Enquiry</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{enquiryEntity.id}</dd>
          <dt>
            <span id="name">Name</span>
          </dt>
          <dd>{enquiryEntity.name}</dd>
          <dt>
            <span id="company">Company</span>
          </dt>
          <dd>{enquiryEntity.company}</dd>
          <dt>
            <span id="email">Email</span>
          </dt>
          <dd>{enquiryEntity.email}</dd>
          <dt>
            <span id="mobile">Mobile</span>
          </dt>
          <dd>{enquiryEntity.mobile}</dd>
          <dt>
            <span id="serviceRequired">Service Required</span>
          </dt>
          <dd>{enquiryEntity.serviceRequired}</dd>
          <dt>
            <span id="message">Message</span>
          </dt>
          <dd>{enquiryEntity.message}</dd>
          <dt>
            <span id="sourcePage">Source Page</span>
          </dt>
          <dd>{enquiryEntity.sourcePage}</dd>
          <dt>
            <span id="consentAt">Consent At</span>
          </dt>
          <dd>{enquiryEntity.consentAt ? <TextFormat value={enquiryEntity.consentAt} type="date" format={APP_DATE_FORMAT} /> : null}</dd>
          <dt>
            <span id="ipHash">Ip Hash</span>
          </dt>
          <dd>{enquiryEntity.ipHash}</dd>
          <dt>
            <span id="status">Status</span>
          </dt>
          <dd>{enquiryEntity.status}</dd>
          <dt>
            <span id="notes">Notes</span>
          </dt>
          <dd>{enquiryEntity.notes}</dd>
          <dt>
            <span id="emailSent">Email Sent</span>
          </dt>
          <dd>{enquiryEntity.emailSent ? 'true' : 'false'}</dd>
          <dt>
            <span id="createdAt">Created At</span>
          </dt>
          <dd>{enquiryEntity.createdAt ? <TextFormat value={enquiryEntity.createdAt} type="date" format={APP_DATE_FORMAT} /> : null}</dd>
          <dt>Product</dt>
          <dd>{enquiryEntity.product ? enquiryEntity.product.name : ''}</dd>
        </dl>
        <Button tag={Link} to="/enquiry" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/enquiry/${enquiryEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default EnquiryDetail;
