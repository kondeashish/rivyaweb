package com.rivya.web.service;

import com.rivya.web.domain.Highlight;
import com.rivya.web.repository.HighlightRepository;
import com.rivya.web.service.dto.HighlightDTO;
import com.rivya.web.service.mapper.HighlightMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.rivya.web.domain.Highlight}.
 */
@Service
@Transactional
public class HighlightService {

    private static final Logger LOG = LoggerFactory.getLogger(HighlightService.class);

    private final HighlightRepository highlightRepository;

    private final HighlightMapper highlightMapper;

    public HighlightService(HighlightRepository highlightRepository, HighlightMapper highlightMapper) {
        this.highlightRepository = highlightRepository;
        this.highlightMapper = highlightMapper;
    }

    /**
     * Save a highlight.
     *
     * @param highlightDTO the entity to save.
     * @return the persisted entity.
     */
    public HighlightDTO save(HighlightDTO highlightDTO) {
        LOG.debug("Request to save Highlight : {}", highlightDTO);
        Highlight highlight = highlightMapper.toEntity(highlightDTO);
        highlight = highlightRepository.save(highlight);
        return highlightMapper.toDto(highlight);
    }

    /**
     * Update a highlight.
     *
     * @param highlightDTO the entity to save.
     * @return the persisted entity.
     */
    public HighlightDTO update(HighlightDTO highlightDTO) {
        LOG.debug("Request to update Highlight : {}", highlightDTO);
        Highlight highlight = highlightMapper.toEntity(highlightDTO);
        highlight = highlightRepository.save(highlight);
        return highlightMapper.toDto(highlight);
    }

    /**
     * Partially update a highlight.
     *
     * @param highlightDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<HighlightDTO> partialUpdate(HighlightDTO highlightDTO) {
        LOG.debug("Request to partially update Highlight : {}", highlightDTO);

        return highlightRepository
            .findById(highlightDTO.getId())
            .map(existingHighlight -> {
                highlightMapper.partialUpdate(existingHighlight, highlightDTO);

                return existingHighlight;
            })
            .map(highlightRepository::save)
            .map(highlightMapper::toDto);
    }

    /**
     * Get all the highlights.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<HighlightDTO> findAll() {
        LOG.debug("Request to get all Highlights");
        return highlightRepository.findAll().stream().map(highlightMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one highlight by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<HighlightDTO> findOne(Long id) {
        LOG.debug("Request to get Highlight : {}", id);
        return highlightRepository.findById(id).map(highlightMapper::toDto);
    }

    /**
     * Delete the highlight by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Highlight : {}", id);
        highlightRepository.deleteById(id);
    }
}
