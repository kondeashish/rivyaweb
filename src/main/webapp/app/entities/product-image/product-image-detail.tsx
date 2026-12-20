import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { byteSize, openFile } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './product-image.reducer';

export const ProductImageDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const productImageEntity = useAppSelector(state => state.productImage.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="productImageDetailsHeading">Product Image</h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">ID</span>
          </dt>
          <dd>{productImageEntity.id}</dd>
          <dt>
            <span id="image">Image</span>
          </dt>
          <dd>
            {productImageEntity.image ? (
              <div>
                {productImageEntity.imageContentType ? (
                  <a onClick={openFile(productImageEntity.imageContentType, productImageEntity.image)}>
                    <img
                      src={`data:${productImageEntity.imageContentType};base64,${productImageEntity.image}`}
                      style={{ maxHeight: '30px' }}
                    />
                  </a>
                ) : null}
                <span>
                  {productImageEntity.imageContentType}, {byteSize(productImageEntity.image)}
                </span>
              </div>
            ) : null}
          </dd>
          <dt>
            <span id="altText">Alt Text</span>
          </dt>
          <dd>{productImageEntity.altText}</dd>
          <dt>
            <span id="sortOrder">Sort Order</span>
          </dt>
          <dd>{productImageEntity.sortOrder}</dd>
          <dt>Product</dt>
          <dd>{productImageEntity.product ? productImageEntity.product.name : ''}</dd>
        </dl>
        <Button tag={Link} to="/product-image" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" /> <span className="d-none d-md-inline">Back</span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/product-image/${productImageEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" /> <span className="d-none d-md-inline">Edit</span>
        </Button>
      </Col>
    </Row>
  );
};

export default ProductImageDetail;
