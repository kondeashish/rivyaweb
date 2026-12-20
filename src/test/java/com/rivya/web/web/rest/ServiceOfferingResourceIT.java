package com.rivya.web.web.rest;

import static com.rivya.web.domain.ServiceOfferingAsserts.*;
import static com.rivya.web.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rivya.web.IntegrationTest;
import com.rivya.web.domain.ServiceOffering;
import com.rivya.web.repository.ServiceOfferingRepository;
import com.rivya.web.service.dto.ServiceOfferingDTO;
import com.rivya.web.service.mapper.ServiceOfferingMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link ServiceOfferingResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ServiceOfferingResourceIT {

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_SLUG = "bidf2b";
    private static final String UPDATED_SLUG = "pd";

    private static final String DEFAULT_SUMMARY = "AAAAAAAAAA";
    private static final String UPDATED_SUMMARY = "BBBBBBBBBB";

    private static final String DEFAULT_BODY = "AAAAAAAAAA";
    private static final String UPDATED_BODY = "BBBBBBBBBB";

    private static final String DEFAULT_OFFERINGS = "AAAAAAAAAA";
    private static final String UPDATED_OFFERINGS = "BBBBBBBBBB";

    private static final String DEFAULT_OFFERINGS_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_OFFERINGS_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_ICON = "AAAAAAAAAA";
    private static final String UPDATED_ICON = "BBBBBBBBBB";

    private static final String DEFAULT_META_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_META_DESCRIPTION = "BBBBBBBBBB";

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;

    private static final Boolean DEFAULT_PUBLISHED = false;
    private static final Boolean UPDATED_PUBLISHED = true;

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/service-offerings";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ServiceOfferingRepository serviceOfferingRepository;

    @Autowired
    private ServiceOfferingMapper serviceOfferingMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restServiceOfferingMockMvc;

    private ServiceOffering serviceOffering;

    private ServiceOffering insertedServiceOffering;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ServiceOffering createEntity() {
        return new ServiceOffering()
            .title(DEFAULT_TITLE)
            .slug(DEFAULT_SLUG)
            .summary(DEFAULT_SUMMARY)
            .body(DEFAULT_BODY)
            .offerings(DEFAULT_OFFERINGS)
            .offeringsTitle(DEFAULT_OFFERINGS_TITLE)
            .icon(DEFAULT_ICON)
            .metaDescription(DEFAULT_META_DESCRIPTION)
            .sortOrder(DEFAULT_SORT_ORDER)
            .published(DEFAULT_PUBLISHED)
            .updatedAt(DEFAULT_UPDATED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ServiceOffering createUpdatedEntity() {
        return new ServiceOffering()
            .title(UPDATED_TITLE)
            .slug(UPDATED_SLUG)
            .summary(UPDATED_SUMMARY)
            .body(UPDATED_BODY)
            .offerings(UPDATED_OFFERINGS)
            .offeringsTitle(UPDATED_OFFERINGS_TITLE)
            .icon(UPDATED_ICON)
            .metaDescription(UPDATED_META_DESCRIPTION)
            .sortOrder(UPDATED_SORT_ORDER)
            .published(UPDATED_PUBLISHED)
            .updatedAt(UPDATED_UPDATED_AT);
    }

    @BeforeEach
    void initTest() {
        serviceOffering = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedServiceOffering != null) {
            serviceOfferingRepository.delete(insertedServiceOffering);
            insertedServiceOffering = null;
        }
    }

    @Test
    @Transactional
    void createServiceOffering() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ServiceOffering
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);
        var returnedServiceOfferingDTO = om.readValue(
            restServiceOfferingMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceOfferingDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ServiceOfferingDTO.class
        );

        // Validate the ServiceOffering in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedServiceOffering = serviceOfferingMapper.toEntity(returnedServiceOfferingDTO);
        assertServiceOfferingUpdatableFieldsEquals(returnedServiceOffering, getPersistedServiceOffering(returnedServiceOffering));

        insertedServiceOffering = returnedServiceOffering;
    }

    @Test
    @Transactional
    void createServiceOfferingWithExistingId() throws Exception {
        // Create the ServiceOffering with an existing ID
        serviceOffering.setId(1L);
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restServiceOfferingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceOfferingDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ServiceOffering in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        serviceOffering.setTitle(null);

        // Create the ServiceOffering, which fails.
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);

        restServiceOfferingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceOfferingDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkSlugIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        serviceOffering.setSlug(null);

        // Create the ServiceOffering, which fails.
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);

        restServiceOfferingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceOfferingDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkSummaryIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        serviceOffering.setSummary(null);

        // Create the ServiceOffering, which fails.
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);

        restServiceOfferingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceOfferingDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPublishedIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        serviceOffering.setPublished(null);

        // Create the ServiceOffering, which fails.
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);

        restServiceOfferingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceOfferingDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllServiceOfferings() throws Exception {
        // Initialize the database
        insertedServiceOffering = serviceOfferingRepository.saveAndFlush(serviceOffering);

        // Get all the serviceOfferingList
        restServiceOfferingMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(serviceOffering.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].slug").value(hasItem(DEFAULT_SLUG)))
            .andExpect(jsonPath("$.[*].summary").value(hasItem(DEFAULT_SUMMARY)))
            .andExpect(jsonPath("$.[*].body").value(hasItem(DEFAULT_BODY)))
            .andExpect(jsonPath("$.[*].offerings").value(hasItem(DEFAULT_OFFERINGS)))
            .andExpect(jsonPath("$.[*].offeringsTitle").value(hasItem(DEFAULT_OFFERINGS_TITLE)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)))
            .andExpect(jsonPath("$.[*].metaDescription").value(hasItem(DEFAULT_META_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].published").value(hasItem(DEFAULT_PUBLISHED)))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }

    @Test
    @Transactional
    void getServiceOffering() throws Exception {
        // Initialize the database
        insertedServiceOffering = serviceOfferingRepository.saveAndFlush(serviceOffering);

        // Get the serviceOffering
        restServiceOfferingMockMvc
            .perform(get(ENTITY_API_URL_ID, serviceOffering.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(serviceOffering.getId().intValue()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.slug").value(DEFAULT_SLUG))
            .andExpect(jsonPath("$.summary").value(DEFAULT_SUMMARY))
            .andExpect(jsonPath("$.body").value(DEFAULT_BODY))
            .andExpect(jsonPath("$.offerings").value(DEFAULT_OFFERINGS))
            .andExpect(jsonPath("$.offeringsTitle").value(DEFAULT_OFFERINGS_TITLE))
            .andExpect(jsonPath("$.icon").value(DEFAULT_ICON))
            .andExpect(jsonPath("$.metaDescription").value(DEFAULT_META_DESCRIPTION))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.published").value(DEFAULT_PUBLISHED))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingServiceOffering() throws Exception {
        // Get the serviceOffering
        restServiceOfferingMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingServiceOffering() throws Exception {
        // Initialize the database
        insertedServiceOffering = serviceOfferingRepository.saveAndFlush(serviceOffering);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the serviceOffering
        ServiceOffering updatedServiceOffering = serviceOfferingRepository.findById(serviceOffering.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedServiceOffering are not directly saved in db
        em.detach(updatedServiceOffering);
        updatedServiceOffering
            .title(UPDATED_TITLE)
            .slug(UPDATED_SLUG)
            .summary(UPDATED_SUMMARY)
            .body(UPDATED_BODY)
            .offerings(UPDATED_OFFERINGS)
            .offeringsTitle(UPDATED_OFFERINGS_TITLE)
            .icon(UPDATED_ICON)
            .metaDescription(UPDATED_META_DESCRIPTION)
            .sortOrder(UPDATED_SORT_ORDER)
            .published(UPDATED_PUBLISHED)
            .updatedAt(UPDATED_UPDATED_AT);
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(updatedServiceOffering);

        restServiceOfferingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, serviceOfferingDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(serviceOfferingDTO))
            )
            .andExpect(status().isOk());

        // Validate the ServiceOffering in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedServiceOfferingToMatchAllProperties(updatedServiceOffering);
    }

    @Test
    @Transactional
    void putNonExistingServiceOffering() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        serviceOffering.setId(longCount.incrementAndGet());

        // Create the ServiceOffering
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restServiceOfferingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, serviceOfferingDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(serviceOfferingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ServiceOffering in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchServiceOffering() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        serviceOffering.setId(longCount.incrementAndGet());

        // Create the ServiceOffering
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restServiceOfferingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(serviceOfferingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ServiceOffering in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamServiceOffering() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        serviceOffering.setId(longCount.incrementAndGet());

        // Create the ServiceOffering
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restServiceOfferingMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(serviceOfferingDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ServiceOffering in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateServiceOfferingWithPatch() throws Exception {
        // Initialize the database
        insertedServiceOffering = serviceOfferingRepository.saveAndFlush(serviceOffering);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the serviceOffering using partial update
        ServiceOffering partialUpdatedServiceOffering = new ServiceOffering();
        partialUpdatedServiceOffering.setId(serviceOffering.getId());

        partialUpdatedServiceOffering
            .slug(UPDATED_SLUG)
            .summary(UPDATED_SUMMARY)
            .body(UPDATED_BODY)
            .offeringsTitle(UPDATED_OFFERINGS_TITLE)
            .icon(UPDATED_ICON)
            .metaDescription(UPDATED_META_DESCRIPTION)
            .published(UPDATED_PUBLISHED);

        restServiceOfferingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedServiceOffering.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedServiceOffering))
            )
            .andExpect(status().isOk());

        // Validate the ServiceOffering in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertServiceOfferingUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedServiceOffering, serviceOffering),
            getPersistedServiceOffering(serviceOffering)
        );
    }

    @Test
    @Transactional
    void fullUpdateServiceOfferingWithPatch() throws Exception {
        // Initialize the database
        insertedServiceOffering = serviceOfferingRepository.saveAndFlush(serviceOffering);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the serviceOffering using partial update
        ServiceOffering partialUpdatedServiceOffering = new ServiceOffering();
        partialUpdatedServiceOffering.setId(serviceOffering.getId());

        partialUpdatedServiceOffering
            .title(UPDATED_TITLE)
            .slug(UPDATED_SLUG)
            .summary(UPDATED_SUMMARY)
            .body(UPDATED_BODY)
            .offerings(UPDATED_OFFERINGS)
            .offeringsTitle(UPDATED_OFFERINGS_TITLE)
            .icon(UPDATED_ICON)
            .metaDescription(UPDATED_META_DESCRIPTION)
            .sortOrder(UPDATED_SORT_ORDER)
            .published(UPDATED_PUBLISHED)
            .updatedAt(UPDATED_UPDATED_AT);

        restServiceOfferingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedServiceOffering.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedServiceOffering))
            )
            .andExpect(status().isOk());

        // Validate the ServiceOffering in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertServiceOfferingUpdatableFieldsEquals(
            partialUpdatedServiceOffering,
            getPersistedServiceOffering(partialUpdatedServiceOffering)
        );
    }

    @Test
    @Transactional
    void patchNonExistingServiceOffering() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        serviceOffering.setId(longCount.incrementAndGet());

        // Create the ServiceOffering
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restServiceOfferingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, serviceOfferingDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(serviceOfferingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ServiceOffering in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchServiceOffering() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        serviceOffering.setId(longCount.incrementAndGet());

        // Create the ServiceOffering
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restServiceOfferingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(serviceOfferingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ServiceOffering in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamServiceOffering() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        serviceOffering.setId(longCount.incrementAndGet());

        // Create the ServiceOffering
        ServiceOfferingDTO serviceOfferingDTO = serviceOfferingMapper.toDto(serviceOffering);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restServiceOfferingMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(serviceOfferingDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ServiceOffering in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteServiceOffering() throws Exception {
        // Initialize the database
        insertedServiceOffering = serviceOfferingRepository.saveAndFlush(serviceOffering);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the serviceOffering
        restServiceOfferingMockMvc
            .perform(delete(ENTITY_API_URL_ID, serviceOffering.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return serviceOfferingRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected ServiceOffering getPersistedServiceOffering(ServiceOffering serviceOffering) {
        return serviceOfferingRepository.findById(serviceOffering.getId()).orElseThrow();
    }

    protected void assertPersistedServiceOfferingToMatchAllProperties(ServiceOffering expectedServiceOffering) {
        assertServiceOfferingAllPropertiesEquals(expectedServiceOffering, getPersistedServiceOffering(expectedServiceOffering));
    }

    protected void assertPersistedServiceOfferingToMatchUpdatableProperties(ServiceOffering expectedServiceOffering) {
        assertServiceOfferingAllUpdatablePropertiesEquals(expectedServiceOffering, getPersistedServiceOffering(expectedServiceOffering));
    }
}
