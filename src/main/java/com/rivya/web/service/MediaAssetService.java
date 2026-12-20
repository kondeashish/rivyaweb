package com.rivya.web.service;

import com.rivya.web.domain.MediaAsset;
import com.rivya.web.repository.MediaAssetRepository;
import com.rivya.web.service.dto.MediaAssetDTO;
import com.rivya.web.service.mapper.MediaAssetMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.rivya.web.domain.MediaAsset}.
 */
@Service
@Transactional
public class MediaAssetService {

    private static final Logger LOG = LoggerFactory.getLogger(MediaAssetService.class);

    private final MediaAssetRepository mediaAssetRepository;

    private final MediaAssetMapper mediaAssetMapper;

    public MediaAssetService(MediaAssetRepository mediaAssetRepository, MediaAssetMapper mediaAssetMapper) {
        this.mediaAssetRepository = mediaAssetRepository;
        this.mediaAssetMapper = mediaAssetMapper;
    }

    /**
     * Save a mediaAsset.
     *
     * @param mediaAssetDTO the entity to save.
     * @return the persisted entity.
     */
    public MediaAssetDTO save(MediaAssetDTO mediaAssetDTO) {
        LOG.debug("Request to save MediaAsset : {}", mediaAssetDTO);
        MediaAsset mediaAsset = mediaAssetMapper.toEntity(mediaAssetDTO);
        mediaAsset = mediaAssetRepository.save(mediaAsset);
        return mediaAssetMapper.toDto(mediaAsset);
    }

    /**
     * Update a mediaAsset.
     *
     * @param mediaAssetDTO the entity to save.
     * @return the persisted entity.
     */
    public MediaAssetDTO update(MediaAssetDTO mediaAssetDTO) {
        LOG.debug("Request to update MediaAsset : {}", mediaAssetDTO);
        MediaAsset mediaAsset = mediaAssetMapper.toEntity(mediaAssetDTO);
        mediaAsset = mediaAssetRepository.save(mediaAsset);
        return mediaAssetMapper.toDto(mediaAsset);
    }

    /**
     * Partially update a mediaAsset.
     *
     * @param mediaAssetDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<MediaAssetDTO> partialUpdate(MediaAssetDTO mediaAssetDTO) {
        LOG.debug("Request to partially update MediaAsset : {}", mediaAssetDTO);

        return mediaAssetRepository
            .findById(mediaAssetDTO.getId())
            .map(existingMediaAsset -> {
                mediaAssetMapper.partialUpdate(existingMediaAsset, mediaAssetDTO);

                return existingMediaAsset;
            })
            .map(mediaAssetRepository::save)
            .map(mediaAssetMapper::toDto);
    }

    /**
     * Get all the mediaAssets.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<MediaAssetDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all MediaAssets");
        return mediaAssetRepository.findAll(pageable).map(mediaAssetMapper::toDto);
    }

    /**
     * Get one mediaAsset by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<MediaAssetDTO> findOne(Long id) {
        LOG.debug("Request to get MediaAsset : {}", id);
        return mediaAssetRepository.findById(id).map(mediaAssetMapper::toDto);
    }

    /**
     * Delete the mediaAsset by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete MediaAsset : {}", id);
        mediaAssetRepository.deleteById(id);
    }
}
