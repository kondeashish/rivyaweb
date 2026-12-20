package com.rivya.web.web.rest;

import com.rivya.web.repository.HighlightRepository;
import com.rivya.web.service.HighlightService;
import com.rivya.web.service.dto.HighlightDTO;
import com.rivya.web.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.rivya.web.domain.Highlight}.
 */
@RestController
@RequestMapping("/api/highlights")
public class HighlightResource {

    private static final Logger LOG = LoggerFactory.getLogger(HighlightResource.class);

    private static final String ENTITY_NAME = "highlight";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final HighlightService highlightService;

    private final HighlightRepository highlightRepository;

    public HighlightResource(HighlightService highlightService, HighlightRepository highlightRepository) {
        this.highlightService = highlightService;
        this.highlightRepository = highlightRepository;
    }

    /**
     * {@code POST  /highlights} : Create a new highlight.
     *
     * @param highlightDTO the highlightDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new highlightDTO, or with status {@code 400 (Bad Request)} if the highlight has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<HighlightDTO> createHighlight(@Valid @RequestBody HighlightDTO highlightDTO) throws URISyntaxException {
        LOG.debug("REST request to save Highlight : {}", highlightDTO);
        if (highlightDTO.getId() != null) {
            throw new BadRequestAlertException("A new highlight cannot already have an ID", ENTITY_NAME, "idexists");
        }
        highlightDTO = highlightService.save(highlightDTO);
        return ResponseEntity.created(new URI("/api/highlights/" + highlightDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, highlightDTO.getId().toString()))
            .body(highlightDTO);
    }

    /**
     * {@code PUT  /highlights/:id} : Updates an existing highlight.
     *
     * @param id the id of the highlightDTO to save.
     * @param highlightDTO the highlightDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated highlightDTO,
     * or with status {@code 400 (Bad Request)} if the highlightDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the highlightDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<HighlightDTO> updateHighlight(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody HighlightDTO highlightDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Highlight : {}, {}", id, highlightDTO);
        if (highlightDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, highlightDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!highlightRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        highlightDTO = highlightService.update(highlightDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, highlightDTO.getId().toString()))
            .body(highlightDTO);
    }

    /**
     * {@code PATCH  /highlights/:id} : Partial updates given fields of an existing highlight, field will ignore if it is null
     *
     * @param id the id of the highlightDTO to save.
     * @param highlightDTO the highlightDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated highlightDTO,
     * or with status {@code 400 (Bad Request)} if the highlightDTO is not valid,
     * or with status {@code 404 (Not Found)} if the highlightDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the highlightDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<HighlightDTO> partialUpdateHighlight(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody HighlightDTO highlightDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Highlight partially : {}, {}", id, highlightDTO);
        if (highlightDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, highlightDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!highlightRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<HighlightDTO> result = highlightService.partialUpdate(highlightDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, highlightDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /highlights} : get all the highlights.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of highlights in body.
     */
    @GetMapping("")
    public List<HighlightDTO> getAllHighlights() {
        LOG.debug("REST request to get all Highlights");
        return highlightService.findAll();
    }

    /**
     * {@code GET  /highlights/:id} : get the "id" highlight.
     *
     * @param id the id of the highlightDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the highlightDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<HighlightDTO> getHighlight(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Highlight : {}", id);
        Optional<HighlightDTO> highlightDTO = highlightService.findOne(id);
        return ResponseUtil.wrapOrNotFound(highlightDTO);
    }

    /**
     * {@code DELETE  /highlights/:id} : delete the "id" highlight.
     *
     * @param id the id of the highlightDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHighlight(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Highlight : {}", id);
        highlightService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
