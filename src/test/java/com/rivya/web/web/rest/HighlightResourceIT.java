package com.rivya.web.web.rest;

import static com.rivya.web.domain.HighlightAsserts.*;
import static com.rivya.web.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rivya.web.IntegrationTest;
import com.rivya.web.domain.Highlight;
import com.rivya.web.domain.enumeration.HighlightGroup;
import com.rivya.web.repository.HighlightRepository;
import com.rivya.web.service.dto.HighlightDTO;
import com.rivya.web.service.mapper.HighlightMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link HighlightResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class HighlightResourceIT {

    private static final HighlightGroup DEFAULT_GROUP_NAME = HighlightGroup.STRENGTH;
    private static final HighlightGroup UPDATED_GROUP_NAME = HighlightGroup.VALUE;

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_BODY = "AAAAAAAAAA";
    private static final String UPDATED_BODY = "BBBBBBBBBB";

    private static final String DEFAULT_ICON = "AAAAAAAAAA";
    private static final String UPDATED_ICON = "BBBBBBBBBB";

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;

    private static final Boolean DEFAULT_PUBLISHED = false;
    private static final Boolean UPDATED_PUBLISHED = true;

    private static final String ENTITY_API_URL = "/api/highlights";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private HighlightRepository highlightRepository;

    @Autowired
    private HighlightMapper highlightMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restHighlightMockMvc;

    private Highlight highlight;

    private Highlight insertedHighlight;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Highlight createEntity() {
        return new Highlight()
            .groupName(DEFAULT_GROUP_NAME)
            .title(DEFAULT_TITLE)
            .body(DEFAULT_BODY)
            .icon(DEFAULT_ICON)
            .sortOrder(DEFAULT_SORT_ORDER)
            .published(DEFAULT_PUBLISHED);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Highlight createUpdatedEntity() {
        return new Highlight()
            .groupName(UPDATED_GROUP_NAME)
            .title(UPDATED_TITLE)
            .body(UPDATED_BODY)
            .icon(UPDATED_ICON)
            .sortOrder(UPDATED_SORT_ORDER)
            .published(UPDATED_PUBLISHED);
    }

    @BeforeEach
    void initTest() {
        highlight = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedHighlight != null) {
            highlightRepository.delete(insertedHighlight);
            insertedHighlight = null;
        }
    }

    @Test
    @Transactional
    void createHighlight() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Highlight
        HighlightDTO highlightDTO = highlightMapper.toDto(highlight);
        var returnedHighlightDTO = om.readValue(
            restHighlightMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(highlightDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            HighlightDTO.class
        );

        // Validate the Highlight in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedHighlight = highlightMapper.toEntity(returnedHighlightDTO);
        assertHighlightUpdatableFieldsEquals(returnedHighlight, getPersistedHighlight(returnedHighlight));

        insertedHighlight = returnedHighlight;
    }

    @Test
    @Transactional
    void createHighlightWithExistingId() throws Exception {
        // Create the Highlight with an existing ID
        highlight.setId(1L);
        HighlightDTO highlightDTO = highlightMapper.toDto(highlight);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restHighlightMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(highlightDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Highlight in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkGroupNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        highlight.setGroupName(null);

        // Create the Highlight, which fails.
        HighlightDTO highlightDTO = highlightMapper.toDto(highlight);

        restHighlightMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(highlightDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        highlight.setTitle(null);

        // Create the Highlight, which fails.
        HighlightDTO highlightDTO = highlightMapper.toDto(highlight);

        restHighlightMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(highlightDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPublishedIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        highlight.setPublished(null);

        // Create the Highlight, which fails.
        HighlightDTO highlightDTO = highlightMapper.toDto(highlight);

        restHighlightMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(highlightDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllHighlights() throws Exception {
        // Initialize the database
        insertedHighlight = highlightRepository.saveAndFlush(highlight);

        // Get all the highlightList
        restHighlightMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(highlight.getId().intValue())))
            .andExpect(jsonPath("$.[*].groupName").value(hasItem(DEFAULT_GROUP_NAME.toString())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].body").value(hasItem(DEFAULT_BODY)))
            .andExpect(jsonPath("$.[*].icon").value(hasItem(DEFAULT_ICON)))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].published").value(hasItem(DEFAULT_PUBLISHED)));
    }

    @Test
    @Transactional
    void getHighlight() throws Exception {
        // Initialize the database
        insertedHighlight = highlightRepository.saveAndFlush(highlight);

        // Get the highlight
        restHighlightMockMvc
            .perform(get(ENTITY_API_URL_ID, highlight.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(highlight.getId().intValue()))
            .andExpect(jsonPath("$.groupName").value(DEFAULT_GROUP_NAME.toString()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.body").value(DEFAULT_BODY))
            .andExpect(jsonPath("$.icon").value(DEFAULT_ICON))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.published").value(DEFAULT_PUBLISHED));
    }

    @Test
    @Transactional
    void getNonExistingHighlight() throws Exception {
        // Get the highlight
        restHighlightMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingHighlight() throws Exception {
        // Initialize the database
        insertedHighlight = highlightRepository.saveAndFlush(highlight);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the highlight
        Highlight updatedHighlight = highlightRepository.findById(highlight.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedHighlight are not directly saved in db
        em.detach(updatedHighlight);
        updatedHighlight
            .groupName(UPDATED_GROUP_NAME)
            .title(UPDATED_TITLE)
            .body(UPDATED_BODY)
            .icon(UPDATED_ICON)
            .sortOrder(UPDATED_SORT_ORDER)
            .published(UPDATED_PUBLISHED);
        HighlightDTO highlightDTO = highlightMapper.toDto(updatedHighlight);

        restHighlightMockMvc
            .perform(
                put(ENTITY_API_URL_ID, highlightDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(highlightDTO))
            )
            .andExpect(status().isOk());

        // Validate the Highlight in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedHighlightToMatchAllProperties(updatedHighlight);
    }

    @Test
    @Transactional
    void putNonExistingHighlight() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        highlight.setId(longCount.incrementAndGet());

        // Create the Highlight
        HighlightDTO highlightDTO = highlightMapper.toDto(highlight);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restHighlightMockMvc
            .perform(
                put(ENTITY_API_URL_ID, highlightDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(highlightDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Highlight in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchHighlight() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        highlight.setId(longCount.incrementAndGet());

        // Create the Highlight
        HighlightDTO highlightDTO = highlightMapper.toDto(highlight);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHighlightMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(highlightDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Highlight in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamHighlight() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        highlight.setId(longCount.incrementAndGet());

        // Create the Highlight
        HighlightDTO highlightDTO = highlightMapper.toDto(highlight);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHighlightMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(highlightDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Highlight in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateHighlightWithPatch() throws Exception {
        // Initialize the database
        insertedHighlight = highlightRepository.saveAndFlush(highlight);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the highlight using partial update
        Highlight partialUpdatedHighlight = new Highlight();
        partialUpdatedHighlight.setId(highlight.getId());

        partialUpdatedHighlight.icon(UPDATED_ICON);

        restHighlightMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedHighlight.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedHighlight))
            )
            .andExpect(status().isOk());

        // Validate the Highlight in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertHighlightUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedHighlight, highlight),
            getPersistedHighlight(highlight)
        );
    }

    @Test
    @Transactional
    void fullUpdateHighlightWithPatch() throws Exception {
        // Initialize the database
        insertedHighlight = highlightRepository.saveAndFlush(highlight);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the highlight using partial update
        Highlight partialUpdatedHighlight = new Highlight();
        partialUpdatedHighlight.setId(highlight.getId());

        partialUpdatedHighlight
            .groupName(UPDATED_GROUP_NAME)
            .title(UPDATED_TITLE)
            .body(UPDATED_BODY)
            .icon(UPDATED_ICON)
            .sortOrder(UPDATED_SORT_ORDER)
            .published(UPDATED_PUBLISHED);

        restHighlightMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedHighlight.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedHighlight))
            )
            .andExpect(status().isOk());

        // Validate the Highlight in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertHighlightUpdatableFieldsEquals(partialUpdatedHighlight, getPersistedHighlight(partialUpdatedHighlight));
    }

    @Test
    @Transactional
    void patchNonExistingHighlight() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        highlight.setId(longCount.incrementAndGet());

        // Create the Highlight
        HighlightDTO highlightDTO = highlightMapper.toDto(highlight);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restHighlightMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, highlightDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(highlightDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Highlight in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchHighlight() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        highlight.setId(longCount.incrementAndGet());

        // Create the Highlight
        HighlightDTO highlightDTO = highlightMapper.toDto(highlight);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHighlightMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(highlightDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Highlight in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamHighlight() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        highlight.setId(longCount.incrementAndGet());

        // Create the Highlight
        HighlightDTO highlightDTO = highlightMapper.toDto(highlight);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restHighlightMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(highlightDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Highlight in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteHighlight() throws Exception {
        // Initialize the database
        insertedHighlight = highlightRepository.saveAndFlush(highlight);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the highlight
        restHighlightMockMvc
            .perform(delete(ENTITY_API_URL_ID, highlight.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return highlightRepository.count();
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

    protected Highlight getPersistedHighlight(Highlight highlight) {
        return highlightRepository.findById(highlight.getId()).orElseThrow();
    }

    protected void assertPersistedHighlightToMatchAllProperties(Highlight expectedHighlight) {
        assertHighlightAllPropertiesEquals(expectedHighlight, getPersistedHighlight(expectedHighlight));
    }

    protected void assertPersistedHighlightToMatchUpdatableProperties(Highlight expectedHighlight) {
        assertHighlightAllUpdatablePropertiesEquals(expectedHighlight, getPersistedHighlight(expectedHighlight));
    }
}
