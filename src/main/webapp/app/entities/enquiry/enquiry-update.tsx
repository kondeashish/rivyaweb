import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { ValidatedField, ValidatedForm } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities as getProducts } from 'app/entities/product/product.reducer';
import { EnquiryStatus } from 'app/shared/model/enumerations/enquiry-status.model';
import { createEntity, getEntity, reset, updateEntity } from './enquiry.reducer';

export const EnquiryUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const products = useAppSelector(state => state.product.entities);
  const enquiryEntity = useAppSelector(state => state.enquiry.entity);
  const loading = useAppSelector(state => state.enquiry.loading);
  const updating = useAppSelector(state => state.enquiry.updating);
  const updateSuccess = useAppSelector(state => state.enquiry.updateSuccess);
  const enquiryStatusValues = Object.keys(EnquiryStatus);

  const handleClose = () => {
    navigate(`/enquiry${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getProducts({}));
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }
    values.consentAt = convertDateTimeToServer(values.consentAt);
    values.createdAt = convertDateTimeToServer(values.createdAt);

    const entity = {
      ...enquiryEntity,
      ...values,
      product: products.find(it => it.id.toString() === values.product?.toString()),
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {
          status: 'NEW',
          consentAt: displayDefaultDateTime(),
          createdAt: displayDefaultDateTime(),
        }
      : {
          status: 'NEW',
          ...enquiryEntity,
          consentAt: convertDateTimeFromServer(enquiryEntity.consentAt),
          createdAt: convertDateTimeFromServer(enquiryEntity.createdAt),
          product: enquiryEntity?.product?.id,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="rivyawebApp.enquiry.home.createOrEditLabel" data-cy="EnquiryCreateUpdateHeading">
            Create or edit a Enquiry
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew ? <ValidatedField name="id" required readOnly id="enquiry-id" label="ID" validate={{ required: true }} /> : null}
              <ValidatedField
                label="Name"
                id="enquiry-name"
                name="name"
                data-cy="name"
                type="text"
                validate={{
                  required: { value: true, message: 'Name is required.' },
                  minLength: { value: 2, message: 'Name must be at least 2 characters.' },
                  maxLength: { value: 100, message: 'Name cannot be longer than 100 characters.' },
                  pattern: { value: /^[A-Za-z .']+$/, message: "Name can contain only letters, spaces, . and '" },
                  validate: v => (v && v.trim().length > 0) || 'Name is required.',
                }}
              />
              <ValidatedField
                label="Company"
                id="enquiry-company"
                name="company"
                data-cy="company"
                type="text"
                validate={{
                  required: { value: true, message: 'Company is required.' },
                  maxLength: { value: 150, message: 'Company cannot be longer than 150 characters.' },
                  validate: v => (v && v.trim().length > 0) || 'Company is required.',
                }}
              />
              <ValidatedField
                label="Email"
                id="enquiry-email"
                name="email"
                data-cy="email"
                type="email"
                validate={{
                  required: { value: true, message: 'Email is required.' },
                  maxLength: { value: 190, message: 'Email cannot be longer than 190 characters.' },
                  pattern: { value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: 'Enter a valid email address.' },
                }}
              />
              <ValidatedField
                label="Mobile"
                id="enquiry-mobile"
                name="mobile"
                data-cy="mobile"
                type="tel"
                inputMode="numeric"
                maxLength={10}
                placeholder="10-digit mobile, e.g. 9876543210"
                onInput={e => {
                  e.currentTarget.value = e.currentTarget.value.replace(/\D/g, '').slice(0, 10);
                }}
                validate={{
                  required: { value: true, message: 'Mobile is required.' },
                  pattern: { value: /^[6-9][0-9]{9}$/, message: 'Enter a valid 10-digit mobile number starting with 6, 7, 8 or 9.' },
                }}
              />
              <ValidatedField
                label="Service Required"
                id="enquiry-serviceRequired"
                name="serviceRequired"
                data-cy="serviceRequired"
                type="text"
                validate={{
                  required: { value: true, message: 'Service required is required.' },
                  maxLength: { value: 150, message: 'Service required cannot be longer than 150 characters.' },
                  validate: v => (v && v.trim().length > 0) || 'Service required is required.',
                }}
              />
              <ValidatedField
                label="Message"
                id="enquiry-message"
                name="message"
                data-cy="message"
                type="textarea"
                validate={{
                  required: { value: true, message: 'Message is required.' },
                  maxLength: { value: 2000, message: 'Message cannot be longer than 2000 characters.' },
                  validate: v => (v && v.trim().length > 0) || 'Message is required.',
                }}
              />
              <ValidatedField
                label="Source Page"
                id="enquiry-sourcePage"
                name="sourcePage"
                data-cy="sourcePage"
                type="text"
                validate={{
                  maxLength: { value: 255, message: 'This field cannot be longer than 255 characters.' },
                }}
              />
              <ValidatedField
                label="Consent At"
                id="enquiry-consentAt"
                name="consentAt"
                data-cy="consentAt"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
                validate={{
                  required: { value: true, message: 'This field is required.' },
                }}
              />
              <ValidatedField
                label="Ip Hash"
                id="enquiry-ipHash"
                name="ipHash"
                data-cy="ipHash"
                type="text"
                validate={{
                  maxLength: { value: 64, message: 'This field cannot be longer than 64 characters.' },
                }}
              />
              <ValidatedField
                label="Status"
                id="enquiry-status"
                name="status"
                data-cy="status"
                type="select"
                validate={{
                  required: { value: true, message: 'Please select a status.' },
                }}
              >
                <option value="" key="0">
                  -- Select a status --
                </option>
                {enquiryStatusValues.map(enquiryStatus => (
                  <option value={enquiryStatus} key={enquiryStatus}>
                    {enquiryStatus}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField label="Notes" id="enquiry-notes" name="notes" data-cy="notes" type="textarea" />
              <ValidatedField label="Email Sent" id="enquiry-emailSent" name="emailSent" data-cy="emailSent" check type="checkbox" />
              <ValidatedField
                label="Created At"
                id="enquiry-createdAt"
                name="createdAt"
                data-cy="createdAt"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
                validate={{
                  required: { value: true, message: 'This field is required.' },
                }}
              />
              <ValidatedField id="enquiry-product" name="product" data-cy="product" label="Product" type="select">
                <option value="" key="0" />
                {products
                  ? products.map(otherEntity => (
                      <option value={otherEntity.id} key={otherEntity.id}>
                        {otherEntity.name}
                      </option>
                    ))
                  : null}
              </ValidatedField>
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/enquiry" replace color="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">Back</span>
              </Button>
              &nbsp;
              <Button color="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp; Save
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default EnquiryUpdate;
