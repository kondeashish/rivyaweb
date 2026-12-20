import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './site-setting.reducer';

export const SiteSettingDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const siteSettingEntity = useAppSelector(state => state.siteSetting.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="siteSettingDetailsHeading">Site Setting</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{siteSettingEntity.id}</dd>
          <dt>
            <span id="settingKey">Setting Key</span>
          </dt>
          <dd>{siteSettingEntity.settingKey}</dd>
          <dt>
            <span id="settingValue">Setting Value</span>
          </dt>
          <dd>{siteSettingEntity.settingValue}</dd>
          <dt>
            <span id="groupName">Group Name</span>
          </dt>
          <dd>{siteSettingEntity.groupName}</dd>
          <dt>
            <span id="label">Label</span>
          </dt>
          <dd>{siteSettingEntity.label}</dd>
          <dt>
            <span id="sortOrder">Sort Order</span>
          </dt>
          <dd>{siteSettingEntity.sortOrder}</dd>
          <dt>
            <span id="updatedAt">Updated At</span>
          </dt>
          <dd>
            {siteSettingEntity.updatedAt ? <TextFormat value={siteSettingEntity.updatedAt} type="date" format={APP_DATE_FORMAT} /> : null}
          </dd>
        </dl>
        <Button tag={Link} to="/site-setting" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/site-setting/${siteSettingEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default SiteSettingDetail;
