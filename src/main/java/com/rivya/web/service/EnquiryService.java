package com.rivya.web.service;

import com.rivya.web.domain.Enquiry;
import com.rivya.web.repository.EnquiryRepository;
import com.rivya.web.service.dto.EnquiryDTO;
import com.rivya.web.service.mapper.EnquiryMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.rivya.web.domain.Enquiry}.
 */
@Service
@Transactional
public class EnquiryService {

    private static final Logger LOG = LoggerFactory.getLogger(EnquiryService.class);

    private final EnquiryRepository enquiryRepository;

    private final EnquiryMapper enquiryMapper;

    public EnquiryService(EnquiryRepository enquiryRepository, EnquiryMapper enquiryMapper) {
        this.enquiryRepository = enquiryRepository;
        this.enquiryMapper = enquiryMapper;
    }

    /**
     * Save a enquiry.
     *
     * @param enquiryDTO the entity to save.
     * @return the persisted entity.
     */
    public EnquiryDTO save(EnquiryDTO enquiryDTO) {
        LOG.debug("Request to save Enquiry : {}", enquiryDTO);
        Enquiry enquiry = enquiryMapper.toEntity(enquiryDTO);
        enquiry = enquiryRepository.save(enquiry);
        return enquiryMapper.toDto(enquiry);
    }

    /**
     * Update a enquiry.
     *
     * @param enquiryDTO the entity to save.
     * @return the persisted entity.
     */
    public EnquiryDTO update(EnquiryDTO enquiryDTO) {
        LOG.debug("Request to update Enquiry : {}", enquiryDTO);
        Enquiry enquiry = enquiryMapper.toEntity(enquiryDTO);
        enquiry = enquiryRepository.save(enquiry);
        return enquiryMapper.toDto(enquiry);
    }

    /**
     * Partially update a enquiry.
     *
     * @param enquiryDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<EnquiryDTO> partialUpdate(EnquiryDTO enquiryDTO) {
        LOG.debug("Request to partially update Enquiry : {}", enquiryDTO);

        return enquiryRepository
            .findById(enquiryDTO.getId())
            .map(existingEnquiry -> {
                enquiryMapper.partialUpdate(existingEnquiry, enquiryDTO);

                return existingEnquiry;
            })
            .map(enquiryRepository::save)
            .map(enquiryMapper::toDto);
    }

    /**
     * Get all the enquiries with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<EnquiryDTO> findAllWithEagerRelationships(Pageable pageable) {
        return enquiryRepository.findAllWithEagerRelationships(pageable).map(enquiryMapper::toDto);
    }

    /**
     * Get one enquiry by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<EnquiryDTO> findOne(Long id) {
        LOG.debug("Request to get Enquiry : {}", id);
        return enquiryRepository.findOneWithEagerRelationships(id).map(enquiryMapper::toDto);
    }

    /**
     * Delete the enquiry by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Enquiry : {}", id);
        enquiryRepository.deleteById(id);
    }
}
