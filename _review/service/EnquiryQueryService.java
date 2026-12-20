package com.rivya.web.service;

import com.rivya.web.domain.*; // for static metamodels
import com.rivya.web.domain.Enquiry;
import com.rivya.web.repository.EnquiryRepository;
import com.rivya.web.service.criteria.EnquiryCriteria;
import com.rivya.web.service.dto.EnquiryDTO;
import com.rivya.web.service.mapper.EnquiryMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Enquiry} entities in the database.
 * The main input is a {@link EnquiryCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link EnquiryDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class EnquiryQueryService extends QueryService<Enquiry> {

    private static final Logger LOG = LoggerFactory.getLogger(EnquiryQueryService.class);

    private final EnquiryRepository enquiryRepository;

    private final EnquiryMapper enquiryMapper;

    public EnquiryQueryService(EnquiryRepository enquiryRepository, EnquiryMapper enquiryMapper) {
        this.enquiryRepository = enquiryRepository;
        this.enquiryMapper = enquiryMapper;
    }

    /**
     * Return a {@link Page} of {@link EnquiryDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<EnquiryDTO> findByCriteria(EnquiryCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Enquiry> specification = createSpecification(criteria);
        return enquiryRepository.findAll(specification, page).map(enquiryMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(EnquiryCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Enquiry> specification = createSpecification(criteria);
        return enquiryRepository.count(specification);
    }

    /**
     * Function to convert {@link EnquiryCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Enquiry> createSpecification(EnquiryCriteria criteria) {
        Specification<Enquiry> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Enquiry_.id),
                buildStringSpecification(criteria.getName(), Enquiry_.name),
                buildStringSpecification(criteria.getCompany(), Enquiry_.company),
                buildStringSpecification(criteria.getEmail(), Enquiry_.email),
                buildStringSpecification(criteria.getMobile(), Enquiry_.mobile),
                buildStringSpecification(criteria.getServiceRequired(), Enquiry_.serviceRequired),
                buildStringSpecification(criteria.getSourcePage(), Enquiry_.sourcePage),
                buildRangeSpecification(criteria.getConsentAt(), Enquiry_.consentAt),
                buildStringSpecification(criteria.getIpHash(), Enquiry_.ipHash),
                buildSpecification(criteria.getStatus(), Enquiry_.status),
                buildSpecification(criteria.getEmailSent(), Enquiry_.emailSent),
                buildRangeSpecification(criteria.getCreatedAt(), Enquiry_.createdAt),
                buildSpecification(criteria.getProductId(), root -> root.join(Enquiry_.product, JoinType.LEFT).get(Product_.id))
            );
        }
        return specification;
    }
}
