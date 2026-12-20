import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { ValidatedField, ValidatedForm } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { createEntity, getEntity, reset, updateEntity } from './site-setting.reducer';

export const SiteSettingUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const siteSettingEntity = useAppSelector(state => state.siteSetting.entity);
  const loading = useAppSelector(state => state.siteSetting.loading);
  const updating = useAppSelector(state => state.siteSetting.updating);
  const updateSuccess = useAppSelector(state => state.siteSetting.updateSuccess);

  const handleClose = () => {
    navigate(`/site-setting${location.search}`);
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
      ...siteSettingEntity,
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
          ...siteSettingEntity,
          updatedAt: convertDateTimeFromServer(siteSettingEntity.updatedAt),
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="rivyawebApp.siteSetting.home.createOrEditLabel" data-cy="SiteSettingCreateUpdateHeading">
            Create or edit a Site Setting
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew ? <ValidatedField name="id" required readOnly id="site-setting-id" label="ID" validate={{ required: true }} /> : null}
              <ValidatedField
                label="Setting Key"
                id="site-setting-settingKey"
                name="settingKey"
                data-cy="settingKey"
                type="text"
                validate={{
                  required: { value: true, message: 'This field is required.' },
                  maxLength: { value: 80, message: 'This field cannot be longer than 80 characters.' },
                  pattern: { value: /^[a-z0-9_]+$/, message: 'This field should follow pattern for ^[a-z0-9_]+.' },
                }}
              />
              <ValidatedField
                label="Setting Value"
                id="site-setting-settingValue"
                name="settingValue"
                data-cy="settingValue"
                type="textarea"
              />
              <ValidatedField
                label="Group Name"
                id="site-setting-groupName"
                name="groupName"
                data-cy="groupName"
                type="text"
                validate={{
                  maxLength: { value: 40, message: 'This field cannot be longer than 40 characters.' },
                }}
              />
              <ValidatedField
                label="Label"
                id="site-setting-label"
                name="label"
                data-cy="label"
                type="text"
                validate={{
                  maxLength: { value: 120, message: 'This field cannot be longer than 120 characters.' },
                }}
              />
              <ValidatedField label="Sort Order" id="site-setting-sortOrder" name="sortOrder" data-cy="sortOrder" type="text" />
              <ValidatedField
                label="Updated At"
                id="site-setting-updatedAt"
                name="updatedAt"
                data-cy="updatedAt"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
              />
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/site-setting" replace color="info">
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

export default SiteSettingUpdate;
