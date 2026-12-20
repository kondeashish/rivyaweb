import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { ValidatedField, ValidatedForm } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { PageKind } from 'app/shared/model/enumerations/page-kind.model';
import { createEntity, getEntity, reset, updateEntity } from './site-page.reducer';

export const SitePageUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const sitePageEntity = useAppSelector(state => state.sitePage.entity);
  const loading = useAppSelector(state => state.sitePage.loading);
  const updating = useAppSelector(state => state.sitePage.updating);
  const updateSuccess = useAppSelector(state => state.sitePage.updateSuccess);
  const pageKindValues = Object.keys(PageKind);

  const handleClose = () => {
    navigate(`/site-page${location.search}`);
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
      ...sitePageEntity,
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
          kind: 'POLICY',
          ...sitePageEntity,
          updatedAt: convertDateTimeFromServer(sitePageEntity.updatedAt),
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="rivyawebApp.sitePage.home.createOrEditLabel" data-cy="SitePageCreateUpdateHeading">
            Create or edit a Site Page
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew ? <ValidatedField name="id" required readOnly id="site-page-id" label="ID" validate={{ required: true }} /> : null}
              <ValidatedField
                label="Title"
                id="site-page-title"
                name="title"
                data-cy="title"
                type="text"
                validate={{
                  required: { value: true, message: 'This field is required.' },
                  maxLength: { value: 200, message: 'This field cannot be longer than 200 characters.' },
                }}
              />
              <ValidatedField
                label="Slug"
                id="site-page-slug"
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
                label="Meta Description"
                id="site-page-metaDescription"
                name="metaDescription"
                data-cy="metaDescription"
                type="text"
                validate={{
                  maxLength: { value: 300, message: 'This field cannot be longer than 300 characters.' },
                }}
              />
              <ValidatedField label="Body" id="site-page-body" name="body" data-cy="body" type="textarea" />
              <ValidatedField label="Kind" id="site-page-kind" name="kind" data-cy="kind" type="select">
                {pageKindValues.map(pageKind => (
                  <option value={pageKind} key={pageKind}>
                    {pageKind}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField label="Published" id="site-page-published" name="published" data-cy="published" check type="checkbox" />
              <ValidatedField label="Sort Order" id="site-page-sortOrder" name="sortOrder" data-cy="sortOrder" type="text" />
              <ValidatedField
                label="Updated At"
                id="site-page-updatedAt"
                name="updatedAt"
                data-cy="updatedAt"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
              />
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/site-page" replace color="info">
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

export default SitePageUpdate;
