package com.rivya.web.service;

import com.rivya.web.domain.SitePage;
import com.rivya.web.repository.SitePageRepository;
import com.rivya.web.service.dto.SitePageDTO;
import com.rivya.web.service.mapper.SitePageMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.rivya.web.domain.SitePage}.
 */
@Service
@Transactional
public class SitePageService {

    private static final Logger LOG = LoggerFactory.getLogger(SitePageService.class);

    private final SitePageRepository sitePageRepository;

    private final SitePageMapper sitePageMapper;

    public SitePageService(SitePageRepository sitePageRepository, SitePageMapper sitePageMapper) {
        this.sitePageRepository = sitePageRepository;
        this.sitePageMapper = sitePageMapper;
    }

    /**
     * Save a sitePage.
     *
     * @param sitePageDTO the entity to save.
     * @return the persisted entity.
     */
    public SitePageDTO save(SitePageDTO sitePageDTO) {
        LOG.debug("Request to save SitePage : {}", sitePageDTO);
        SitePage sitePage = sitePageMapper.toEntity(sitePageDTO);
        sitePage = sitePageRepository.save(sitePage);
        return sitePageMapper.toDto(sitePage);
    }

    /**
     * Update a sitePage.
     *
     * @param sitePageDTO the entity to save.
     * @return the persisted entity.
     */
    public SitePageDTO update(SitePageDTO sitePageDTO) {
        LOG.debug("Request to update SitePage : {}", sitePageDTO);
        SitePage sitePage = sitePageMapper.toEntity(sitePageDTO);
        sitePage = sitePageRepository.save(sitePage);
        return sitePageMapper.toDto(sitePage);
    }

    /**
     * Partially update a sitePage.
     *
     * @param sitePageDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SitePageDTO> partialUpdate(SitePageDTO sitePageDTO) {
        LOG.debug("Request to partially update SitePage : {}", sitePageDTO);

        return sitePageRepository
            .findById(sitePageDTO.getId())
            .map(existingSitePage -> {
                sitePageMapper.partialUpdate(existingSitePage, sitePageDTO);

                return existingSitePage;
            })
            .map(sitePageRepository::save)
            .map(sitePageMapper::toDto);
    }

    /**
     * Get all the sitePages.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<SitePageDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all SitePages");
        return sitePageRepository.findAll(pageable).map(sitePageMapper::toDto);
    }

    /**
     * Get one sitePage by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SitePageDTO> findOne(Long id) {
        LOG.debug("Request to get SitePage : {}", id);
        return sitePageRepository.findById(id).map(sitePageMapper::toDto);
    }

    /**
     * Delete the sitePage by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete SitePage : {}", id);
        sitePageRepository.deleteById(id);
    }
}
