import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './product.reducer';

export const ProductDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const productEntity = useAppSelector(state => state.product.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="productDetailsHeading">Product</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{productEntity.id}</dd>
          <dt>
            <span id="name">Name</span>
          </dt>
          <dd>{productEntity.name}</dd>
          <dt>
            <span id="slug">Slug</span>
          </dt>
          <dd>{productEntity.slug}</dd>
          <dt>
            <span id="tagline">Tagline</span>
          </dt>
          <dd>{productEntity.tagline}</dd>
          <dt>
            <span id="category">Category</span>
          </dt>
          <dd>{productEntity.category}</dd>
          <dt>
            <span id="summary">Summary</span>
          </dt>
          <dd>{productEntity.summary}</dd>
          <dt>
            <span id="body">Body</span>
          </dt>
          <dd>{productEntity.body}</dd>
          <dt>
            <span id="features">Features</span>
          </dt>
          <dd>{productEntity.features}</dd>
          <dt>
            <span id="benefits">Benefits</span>
          </dt>
          <dd>{productEntity.benefits}</dd>
          <dt>
            <span id="icon">Icon</span>
          </dt>
          <dd>{productEntity.icon}</dd>
          <dt>
            <span id="metaDescription">Meta Description</span>
          </dt>
          <dd>{productEntity.metaDescription}</dd>
          <dt>
            <span id="featured">Featured</span>
          </dt>
          <dd>{productEntity.featured ? 'true' : 'false'}</dd>
          <dt>
            <span id="published">Published</span>
          </dt>
          <dd>{productEntity.published ? 'true' : 'false'}</dd>
          <dt>
            <span id="sampleContent">Sample Content</span>
          </dt>
          <dd>{productEntity.sampleContent ? 'true' : 'false'}</dd>
          <dt>
            <span id="sortOrder">Sort Order</span>
          </dt>
          <dd>{productEntity.sortOrder}</dd>
          <dt>
            <span id="updatedAt">Updated At</span>
          </dt>
          <dd>{productEntity.updatedAt ? <TextFormat value={productEntity.updatedAt} type="date" format={APP_DATE_FORMAT} /> : null}</dd>
        </dl>
        <Button tag={Link} to="/product" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/product/${productEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default ProductDetail;
