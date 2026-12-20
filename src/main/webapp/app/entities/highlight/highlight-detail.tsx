import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import {} from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './highlight.reducer';

export const HighlightDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const highlightEntity = useAppSelector(state => state.highlight.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="highlightDetailsHeading">Highlight</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{highlightEntity.id}</dd>
          <dt>
            <span id="groupName">Group Name</span>
          </dt>
          <dd>{highlightEntity.groupName}</dd>
          <dt>
            <span id="title">Title</span>
          </dt>
          <dd>{highlightEntity.title}</dd>
          <dt>
            <span id="body">Body</span>
          </dt>
          <dd>{highlightEntity.body}</dd>
          <dt>
            <span id="icon">Icon</span>
          </dt>
          <dd>{highlightEntity.icon}</dd>
          <dt>
            <span id="sortOrder">Sort Order</span>
          </dt>
          <dd>{highlightEntity.sortOrder}</dd>
          <dt>
            <span id="published">Published</span>
          </dt>
          <dd>{highlightEntity.published ? 'true' : 'false'}</dd>
        </dl>
        <Button tag={Link} to="/highlight" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/highlight/${highlightEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default HighlightDetail;
