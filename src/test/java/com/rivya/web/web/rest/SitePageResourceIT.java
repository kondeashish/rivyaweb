package com.rivya.web.web.rest;

import static com.rivya.web.domain.SitePageAsserts.*;
import static com.rivya.web.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rivya.web.IntegrationTest;
import com.rivya.web.domain.SitePage;
import com.rivya.web.domain.enumeration.PageKind;
import com.rivya.web.repository.SitePageRepository;
import com.rivya.web.service.dto.SitePageDTO;
import com.rivya.web.service.mapper.SitePageMapper;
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
 * Integration tests for the {@link SitePageResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SitePageResourceIT {

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_SLUG = "3yaio";
    private static final String UPDATED_SLUG = "6t";

    private static final String DEFAULT_META_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_META_DESCRIPTION = "BBBBBBBBBB";

    private static final String DEFAULT_BODY = "AAAAAAAAAA";
    private static final String UPDATED_BODY = "BBBBBBBBBB";

    private static final PageKind DEFAULT_KIND = PageKind.POLICY;
    private static final PageKind UPDATED_KIND = PageKind.HELP;

    private static final Boolean DEFAULT_PUBLISHED = false;
    private static final Boolean UPDATED_PUBLISHED = true;

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/site-pages";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SitePageRepository sitePageRepository;

    @Autowired
    private SitePageMapper sitePageMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSitePageMockMvc;

    private SitePage sitePage;

    private SitePage insertedSitePage;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SitePage createEntity() {
        return new SitePage()
            .title(DEFAULT_TITLE)
            .slug(DEFAULT_SLUG)
            .metaDescription(DEFAULT_META_DESCRIPTION)
            .body(DEFAULT_BODY)
            .kind(DEFAULT_KIND)
            .published(DEFAULT_PUBLISHED)
            .sortOrder(DEFAULT_SORT_ORDER)
            .updatedAt(DEFAULT_UPDATED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SitePage createUpdatedEntity() {
        return new SitePage()
            .title(UPDATED_TITLE)
            .slug(UPDATED_SLUG)
            .metaDescription(UPDATED_META_DESCRIPTION)
            .body(UPDATED_BODY)
            .kind(UPDATED_KIND)
            .published(UPDATED_PUBLISHED)
            .sortOrder(UPDATED_SORT_ORDER)
            .updatedAt(UPDATED_UPDATED_AT);
    }

    @BeforeEach
    void initTest() {
        sitePage = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSitePage != null) {
            sitePageRepository.delete(insertedSitePage);
            insertedSitePage = null;
        }
    }

    @Test
    @Transactional
    void createSitePage() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the SitePage
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);
        var returnedSitePageDTO = om.readValue(
            restSitePageMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sitePageDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SitePageDTO.class
        );

        // Validate the SitePage in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSitePage = sitePageMapper.toEntity(returnedSitePageDTO);
        assertSitePageUpdatableFieldsEquals(returnedSitePage, getPersistedSitePage(returnedSitePage));

        insertedSitePage = returnedSitePage;
    }

    @Test
    @Transactional
    void createSitePageWithExistingId() throws Exception {
        // Create the SitePage with an existing ID
        sitePage.setId(1L);
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSitePageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sitePageDTO)))
            .andExpect(status().isBadRequest());

        // Validate the SitePage in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        sitePage.setTitle(null);

        // Create the SitePage, which fails.
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);

        restSitePageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sitePageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkSlugIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        sitePage.setSlug(null);

        // Create the SitePage, which fails.
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);

        restSitePageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sitePageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkKindIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        sitePage.setKind(null);

        // Create the SitePage, which fails.
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);

        restSitePageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sitePageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPublishedIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        sitePage.setPublished(null);

        // Create the SitePage, which fails.
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);

        restSitePageMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sitePageDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSitePages() throws Exception {
        // Initialize the database
        insertedSitePage = sitePageRepository.saveAndFlush(sitePage);

        // Get all the sitePageList
        restSitePageMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(sitePage.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].slug").value(hasItem(DEFAULT_SLUG)))
            .andExpect(jsonPath("$.[*].metaDescription").value(hasItem(DEFAULT_META_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].body").value(hasItem(DEFAULT_BODY)))
            .andExpect(jsonPath("$.[*].kind").value(hasItem(DEFAULT_KIND.toString())))
            .andExpect(jsonPath("$.[*].published").value(hasItem(DEFAULT_PUBLISHED)))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }

    @Test
    @Transactional
    void getSitePage() throws Exception {
        // Initialize the database
        insertedSitePage = sitePageRepository.saveAndFlush(sitePage);

        // Get the sitePage
        restSitePageMockMvc
            .perform(get(ENTITY_API_URL_ID, sitePage.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(sitePage.getId().intValue()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.slug").value(DEFAULT_SLUG))
            .andExpect(jsonPath("$.metaDescription").value(DEFAULT_META_DESCRIPTION))
            .andExpect(jsonPath("$.body").value(DEFAULT_BODY))
            .andExpect(jsonPath("$.kind").value(DEFAULT_KIND.toString()))
            .andExpect(jsonPath("$.published").value(DEFAULT_PUBLISHED))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingSitePage() throws Exception {
        // Get the sitePage
        restSitePageMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSitePage() throws Exception {
        // Initialize the database
        insertedSitePage = sitePageRepository.saveAndFlush(sitePage);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the sitePage
        SitePage updatedSitePage = sitePageRepository.findById(sitePage.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSitePage are not directly saved in db
        em.detach(updatedSitePage);
        updatedSitePage
            .title(UPDATED_TITLE)
            .slug(UPDATED_SLUG)
            .metaDescription(UPDATED_META_DESCRIPTION)
            .body(UPDATED_BODY)
            .kind(UPDATED_KIND)
            .published(UPDATED_PUBLISHED)
            .sortOrder(UPDATED_SORT_ORDER)
            .updatedAt(UPDATED_UPDATED_AT);
        SitePageDTO sitePageDTO = sitePageMapper.toDto(updatedSitePage);

        restSitePageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, sitePageDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(sitePageDTO))
            )
            .andExpect(status().isOk());

        // Validate the SitePage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSitePageToMatchAllProperties(updatedSitePage);
    }

    @Test
    @Transactional
    void putNonExistingSitePage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sitePage.setId(longCount.incrementAndGet());

        // Create the SitePage
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSitePageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, sitePageDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(sitePageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SitePage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSitePage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sitePage.setId(longCount.incrementAndGet());

        // Create the SitePage
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSitePageMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(sitePageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SitePage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSitePage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sitePage.setId(longCount.incrementAndGet());

        // Create the SitePage
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSitePageMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sitePageDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SitePage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSitePageWithPatch() throws Exception {
        // Initialize the database
        insertedSitePage = sitePageRepository.saveAndFlush(sitePage);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the sitePage using partial update
        SitePage partialUpdatedSitePage = new SitePage();
        partialUpdatedSitePage.setId(sitePage.getId());

        partialUpdatedSitePage
            .slug(UPDATED_SLUG)
            .metaDescription(UPDATED_META_DESCRIPTION)
            .body(UPDATED_BODY)
            .published(UPDATED_PUBLISHED)
            .sortOrder(UPDATED_SORT_ORDER)
            .updatedAt(UPDATED_UPDATED_AT);

        restSitePageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSitePage.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSitePage))
            )
            .andExpect(status().isOk());

        // Validate the SitePage in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSitePageUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedSitePage, sitePage), getPersistedSitePage(sitePage));
    }

    @Test
    @Transactional
    void fullUpdateSitePageWithPatch() throws Exception {
        // Initialize the database
        insertedSitePage = sitePageRepository.saveAndFlush(sitePage);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the sitePage using partial update
        SitePage partialUpdatedSitePage = new SitePage();
        partialUpdatedSitePage.setId(sitePage.getId());

        partialUpdatedSitePage
            .title(UPDATED_TITLE)
            .slug(UPDATED_SLUG)
            .metaDescription(UPDATED_META_DESCRIPTION)
            .body(UPDATED_BODY)
            .kind(UPDATED_KIND)
            .published(UPDATED_PUBLISHED)
            .sortOrder(UPDATED_SORT_ORDER)
            .updatedAt(UPDATED_UPDATED_AT);

        restSitePageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSitePage.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSitePage))
            )
            .andExpect(status().isOk());

        // Validate the SitePage in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSitePageUpdatableFieldsEquals(partialUpdatedSitePage, getPersistedSitePage(partialUpdatedSitePage));
    }

    @Test
    @Transactional
    void patchNonExistingSitePage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sitePage.setId(longCount.incrementAndGet());

        // Create the SitePage
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSitePageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, sitePageDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(sitePageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SitePage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSitePage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sitePage.setId(longCount.incrementAndGet());

        // Create the SitePage
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSitePageMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(sitePageDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SitePage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSitePage() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sitePage.setId(longCount.incrementAndGet());

        // Create the SitePage
        SitePageDTO sitePageDTO = sitePageMapper.toDto(sitePage);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSitePageMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(sitePageDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SitePage in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSitePage() throws Exception {
        // Initialize the database
        insertedSitePage = sitePageRepository.saveAndFlush(sitePage);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the sitePage
        restSitePageMockMvc
            .perform(delete(ENTITY_API_URL_ID, sitePage.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return sitePageRepository.count();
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

    protected SitePage getPersistedSitePage(SitePage sitePage) {
        return sitePageRepository.findById(sitePage.getId()).orElseThrow();
    }

    protected void assertPersistedSitePageToMatchAllProperties(SitePage expectedSitePage) {
        assertSitePageAllPropertiesEquals(expectedSitePage, getPersistedSitePage(expectedSitePage));
    }

    protected void assertPersistedSitePageToMatchUpdatableProperties(SitePage expectedSitePage) {
        assertSitePageAllUpdatablePropertiesEquals(expectedSitePage, getPersistedSitePage(expectedSitePage));
    }
}
