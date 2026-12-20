import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { ValidatedField, ValidatedForm } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { HighlightGroup } from 'app/shared/model/enumerations/highlight-group.model';
import { createEntity, getEntity, reset, updateEntity } from './highlight.reducer';

export const HighlightUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const highlightEntity = useAppSelector(state => state.highlight.entity);
  const loading = useAppSelector(state => state.highlight.loading);
  const updating = useAppSelector(state => state.highlight.updating);
  const updateSuccess = useAppSelector(state => state.highlight.updateSuccess);
  const highlightGroupValues = Object.keys(HighlightGroup);

  const handleClose = () => {
    navigate('/highlight');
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

    const entity = {
      ...highlightEntity,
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
      ? {}
      : {
          groupName: 'STRENGTH',
          ...highlightEntity,
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="rivyawebApp.highlight.home.createOrEditLabel" data-cy="HighlightCreateUpdateHeading">
            Create or edit a Highlight
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew ? <ValidatedField name="id" required readOnly id="highlight-id" label="ID" validate={{ required: true }} /> : null}
              <ValidatedField label="Group Name" id="highlight-groupName" name="groupName" data-cy="groupName" type="select">
                {highlightGroupValues.map(highlightGroup => (
                  <option value={highlightGroup} key={highlightGroup}>
                    {highlightGroup}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label="Title"
                id="highlight-title"
                name="title"
                data-cy="title"
                type="text"
                validate={{
                  required: { value: true, message: 'This field is required.' },
                  maxLength: { value: 150, message: 'This field cannot be longer than 150 characters.' },
                }}
              />
              <ValidatedField
                label="Body"
                id="highlight-body"
                name="body"
                data-cy="body"
                type="text"
                validate={{
                  maxLength: { value: 500, message: 'This field cannot be longer than 500 characters.' },
                }}
              />
              <ValidatedField
                label="Icon"
                id="highlight-icon"
                name="icon"
                data-cy="icon"
                type="text"
                validate={{
                  maxLength: { value: 40, message: 'This field cannot be longer than 40 characters.' },
                }}
              />
              <ValidatedField label="Sort Order" id="highlight-sortOrder" name="sortOrder" data-cy="sortOrder" type="text" />
              <ValidatedField label="Published" id="highlight-published" name="published" data-cy="published" check type="checkbox" />
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/highlight" replace color="info">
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

export default HighlightUpdate;
