package com.rivya.web.web.rest;

import com.rivya.web.repository.EnquiryRepository;
import com.rivya.web.service.EnquiryQueryService;
import com.rivya.web.service.EnquiryService;
import com.rivya.web.service.criteria.EnquiryCriteria;
import com.rivya.web.service.dto.EnquiryDTO;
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
 * REST controller for managing {@link com.rivya.web.domain.Enquiry}.
 */
@RestController
@RequestMapping("/api/enquiries")
public class EnquiryResource {

    private static final Logger LOG = LoggerFactory.getLogger(EnquiryResource.class);

    private static final String ENTITY_NAME = "enquiry";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final EnquiryService enquiryService;

    private final EnquiryRepository enquiryRepository;

    private final EnquiryQueryService enquiryQueryService;

    public EnquiryResource(EnquiryService enquiryService, EnquiryRepository enquiryRepository, EnquiryQueryService enquiryQueryService) {
        this.enquiryService = enquiryService;
        this.enquiryRepository = enquiryRepository;
        this.enquiryQueryService = enquiryQueryService;
    }

    /**
     * {@code POST  /enquiries} : Create a new enquiry.
     *
     * @param enquiryDTO the enquiryDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new enquiryDTO, or with status {@code 400 (Bad Request)} if the enquiry has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<EnquiryDTO> createEnquiry(@Valid @RequestBody EnquiryDTO enquiryDTO) throws URISyntaxException {
        LOG.debug("REST request to save Enquiry : {}", enquiryDTO);
        if (enquiryDTO.getId() != null) {
            throw new BadRequestAlertException("A new enquiry cannot already have an ID", ENTITY_NAME, "idexists");
        }
        enquiryDTO = enquiryService.save(enquiryDTO);
        return ResponseEntity.created(new URI("/api/enquiries/" + enquiryDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, enquiryDTO.getId().toString()))
            .body(enquiryDTO);
    }

    /**
     * {@code PUT  /enquiries/:id} : Updates an existing enquiry.
     *
     * @param id the id of the enquiryDTO to save.
     * @param enquiryDTO the enquiryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated enquiryDTO,
     * or with status {@code 400 (Bad Request)} if the enquiryDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the enquiryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<EnquiryDTO> updateEnquiry(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody EnquiryDTO enquiryDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Enquiry : {}, {}", id, enquiryDTO);
        if (enquiryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, enquiryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!enquiryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        enquiryDTO = enquiryService.update(enquiryDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, enquiryDTO.getId().toString()))
            .body(enquiryDTO);
    }

    /**
     * {@code PATCH  /enquiries/:id} : Partial updates given fields of an existing enquiry, field will ignore if it is null
     *
     * @param id the id of the enquiryDTO to save.
     * @param enquiryDTO the enquiryDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated enquiryDTO,
     * or with status {@code 400 (Bad Request)} if the enquiryDTO is not valid,
     * or with status {@code 404 (Not Found)} if the enquiryDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the enquiryDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<EnquiryDTO> partialUpdateEnquiry(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody EnquiryDTO enquiryDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Enquiry partially : {}, {}", id, enquiryDTO);
        if (enquiryDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, enquiryDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!enquiryRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<EnquiryDTO> result = enquiryService.partialUpdate(enquiryDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, enquiryDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /enquiries} : get all the enquiries.
     *
     * @param pageable the pagination information.
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of enquiries in body.
     */
    @GetMapping("")
    public ResponseEntity<List<EnquiryDTO>> getAllEnquiries(
        EnquiryCriteria criteria,
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get Enquiries by criteria: {}", criteria);

        Page<EnquiryDTO> page = enquiryQueryService.findByCriteria(criteria, pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /enquiries/count} : count all the enquiries.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countEnquiries(EnquiryCriteria criteria) {
        LOG.debug("REST request to count Enquiries by criteria: {}", criteria);
        return ResponseEntity.ok().body(enquiryQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /enquiries/:id} : get the "id" enquiry.
     *
     * @param id the id of the enquiryDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the enquiryDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<EnquiryDTO> getEnquiry(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Enquiry : {}", id);
        Optional<EnquiryDTO> enquiryDTO = enquiryService.findOne(id);
        return ResponseUtil.wrapOrNotFound(enquiryDTO);
    }

    /**
     * {@code DELETE  /enquiries/:id} : delete the "id" enquiry.
     *
     * @param id the id of the enquiryDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnquiry(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Enquiry : {}", id);
        enquiryService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
