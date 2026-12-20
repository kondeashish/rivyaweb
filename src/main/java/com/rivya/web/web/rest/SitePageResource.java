package com.rivya.web.web.rest;

import com.rivya.web.repository.SitePageRepository;
import com.rivya.web.service.SitePageService;
import com.rivya.web.service.dto.SitePageDTO;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.rivya.web.domain.SitePage}.
 */
@RestController
@RequestMapping("/api/site-pages")
public class SitePageResource {

    private static final Logger LOG = LoggerFactory.getLogger(SitePageResource.class);

    private static final String ENTITY_NAME = "sitePage";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final SitePageService sitePageService;

    private final SitePageRepository sitePageRepository;

    public SitePageResource(SitePageService sitePageService, SitePageRepository sitePageRepository) {
        this.sitePageService = sitePageService;
        this.sitePageRepository = sitePageRepository;
    }

    /**
     * {@code POST  /site-pages} : Create a new sitePage.
     *
     * @param sitePageDTO the sitePageDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new sitePageDTO, or with status {@code 400 (Bad Request)} if the sitePage has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<SitePageDTO> createSitePage(@Valid @RequestBody SitePageDTO sitePageDTO) throws URISyntaxException {
        LOG.debug("REST request to save SitePage : {}", sitePageDTO);
        if (sitePageDTO.getId() != null) {
            throw new BadRequestAlertException("A new sitePage cannot already have an ID", ENTITY_NAME, "idexists");
        }
        sitePageDTO = sitePageService.save(sitePageDTO);
        return ResponseEntity.created(new URI("/api/site-pages/" + sitePageDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, sitePageDTO.getId().toString()))
            .body(sitePageDTO);
    }

    /**
     * {@code PUT  /site-pages/:id} : Updates an existing sitePage.
     *
     * @param id the id of the sitePageDTO to save.
     * @param sitePageDTO the sitePageDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated sitePageDTO,
     * or with status {@code 400 (Bad Request)} if the sitePageDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the sitePageDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<SitePageDTO> updateSitePage(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody SitePageDTO sitePageDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update SitePage : {}, {}", id, sitePageDTO);
        if (sitePageDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, sitePageDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!sitePageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        sitePageDTO = sitePageService.update(sitePageDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, sitePageDTO.getId().toString()))
            .body(sitePageDTO);
    }

    /**
     * {@code PATCH  /site-pages/:id} : Partial updates given fields of an existing sitePage, field will ignore if it is null
     *
     * @param id the id of the sitePageDTO to save.
     * @param sitePageDTO the sitePageDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated sitePageDTO,
     * or with status {@code 400 (Bad Request)} if the sitePageDTO is not valid,
     * or with status {@code 404 (Not Found)} if the sitePageDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the sitePageDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<SitePageDTO> partialUpdateSitePage(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody SitePageDTO sitePageDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update SitePage partially : {}, {}", id, sitePageDTO);
        if (sitePageDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, sitePageDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!sitePageRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SitePageDTO> result = sitePageService.partialUpdate(sitePageDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, sitePageDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /site-pages} : get all the sitePages.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of sitePages in body.
     */
    @GetMapping("")
    public ResponseEntity<List<SitePageDTO>> getAllSitePages(@org.springdoc.core.annotations.ParameterObject Pageable pageable) {
        LOG.debug("REST request to get a page of SitePages");
        Page<SitePageDTO> page = sitePageService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /site-pages/:id} : get the "id" sitePage.
     *
     * @param id the id of the sitePageDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the sitePageDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SitePageDTO> getSitePage(@PathVariable("id") Long id) {
        LOG.debug("REST request to get SitePage : {}", id);
        Optional<SitePageDTO> sitePageDTO = sitePageService.findOne(id);
        return ResponseUtil.wrapOrNotFound(sitePageDTO);
    }

    /**
     * {@code DELETE  /site-pages/:id} : delete the "id" sitePage.
     *
     * @param id the id of the sitePageDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSitePage(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete SitePage : {}", id);
        sitePageService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
