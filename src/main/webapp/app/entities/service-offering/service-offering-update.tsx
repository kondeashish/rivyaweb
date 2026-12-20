import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { ValidatedField, ValidatedForm } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { createEntity, getEntity, reset, updateEntity } from './service-offering.reducer';

export const ServiceOfferingUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const serviceOfferingEntity = useAppSelector(state => state.serviceOffering.entity);
  const loading = useAppSelector(state => state.serviceOffering.loading);
  const updating = useAppSelector(state => state.serviceOffering.updating);
  const updateSuccess = useAppSelector(state => state.serviceOffering.updateSuccess);

  const handleClose = () => {
    navigate(`/service-offering${location.search}`);
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }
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
    if (values.sortOrder !== undefined && typeof values.sortOrder !== 'number') {
      values.sortOrder = Number(values.sortOrder);
    }
    values.updatedAt = convertDateTimeToServer(values.updatedAt);

    const entity = {
      ...serviceOfferingEntity,
      ...values,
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
          updatedAt: displayDefaultDateTime(),
        }
      : {
          ...serviceOfferingEntity,
          updatedAt: convertDateTimeFromServer(serviceOfferingEntity.updatedAt),
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="rivyawebApp.serviceOffering.home.createOrEditLabel" data-cy="ServiceOfferingCreateUpdateHeading">
            Create or edit a Service Offering
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew ? (
                <ValidatedField name="id" required readOnly id="service-offering-id" label="ID" validate={{ required: true }} />
              ) : null}
              <ValidatedField
                label="Title"
                id="service-offering-title"
                name="title"
                data-cy="title"
                type="text"
                validate={{
                  required: { value: true, message: 'This field is required.' },
                  maxLength: { value: 160, message: 'This field cannot be longer than 160 characters.' },
                }}
              />
              <ValidatedField
                label="Slug"
                id="service-offering-slug"
                name="slug"
                data-cy="slug"
                type="text"
                validate={{
                  required: { value: true, message: 'This field is required.' },
                  maxLength: { value: 120, message: 'This field cannot be longer than 120 characters.' },
                  pattern: { value: /^[a-z0-9-]+$/, message: 'This field should follow pattern for ^[a-z0-9-]+.' },
                }}
              />
              <ValidatedField
                label="Summary"
                id="service-offering-summary"
                name="summary"
                data-cy="summary"
                type="text"
                validate={{
                  required: { value: true, message: 'This field is required.' },
                  maxLength: { value: 400, message: 'This field cannot be longer than 400 characters.' },
                }}
              />
              <ValidatedField label="Body" id="service-offering-body" name="body" data-cy="body" type="textarea" />
              <ValidatedField label="Offerings" id="service-offering-offerings" name="offerings" data-cy="offerings" type="textarea" />
              <ValidatedField
                label="Offerings Title"
                id="service-offering-offeringsTitle"
                name="offeringsTitle"
                data-cy="offeringsTitle"
                type="text"
                validate={{
                  maxLength: { value: 80, message: 'This field cannot be longer than 80 characters.' },
                }}
              />
              <ValidatedField
                label="Icon"
                id="service-offering-icon"
                name="icon"
                data-cy="icon"
                type="text"
                validate={{
                  maxLength: { value: 40, message: 'This field cannot be longer than 40 characters.' },
                }}
              />
              <ValidatedField
                label="Meta Description"
                id="service-offering-metaDescription"
                name="metaDescription"
                data-cy="metaDescription"
                type="text"
                validate={{
                  maxLength: { value: 300, message: 'This field cannot be longer than 300 characters.' },
                }}
              />
              <ValidatedField label="Sort Order" id="service-offering-sortOrder" name="sortOrder" data-cy="sortOrder" type="text" />
              <ValidatedField
                label="Published"
                id="service-offering-published"
                name="published"
                data-cy="published"
                check
                type="checkbox"
              />
              <ValidatedField
                label="Updated At"
                id="service-offering-updatedAt"
                name="updatedAt"
                data-cy="updatedAt"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
              />
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/service-offering" replace color="info">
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

export default ServiceOfferingUpdate;
