package com.rivya.web.web.rest;

import static com.rivya.web.domain.SiteSettingAsserts.*;
import static com.rivya.web.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rivya.web.IntegrationTest;
import com.rivya.web.domain.SiteSetting;
import com.rivya.web.repository.SiteSettingRepository;
import com.rivya.web.service.dto.SiteSettingDTO;
import com.rivya.web.service.mapper.SiteSettingMapper;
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
 * Integration tests for the {@link SiteSettingResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SiteSettingResourceIT {

    private static final String DEFAULT_SETTING_KEY = "i80";
    private static final String UPDATED_SETTING_KEY = "9yy";

    private static final String DEFAULT_SETTING_VALUE = "AAAAAAAAAA";
    private static final String UPDATED_SETTING_VALUE = "BBBBBBBBBB";

    private static final String DEFAULT_GROUP_NAME = "AAAAAAAAAA";
    private static final String UPDATED_GROUP_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_LABEL = "AAAAAAAAAA";
    private static final String UPDATED_LABEL = "BBBBBBBBBB";

    private static final Integer DEFAULT_SORT_ORDER = 1;
    private static final Integer UPDATED_SORT_ORDER = 2;
    private static final Integer SMALLER_SORT_ORDER = 1 - 1;

    private static final Instant DEFAULT_UPDATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_UPDATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/site-settings";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SiteSettingRepository siteSettingRepository;

    @Autowired
    private SiteSettingMapper siteSettingMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSiteSettingMockMvc;

    private SiteSetting siteSetting;

    private SiteSetting insertedSiteSetting;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SiteSetting createEntity() {
        return new SiteSetting()
            .settingKey(DEFAULT_SETTING_KEY)
            .settingValue(DEFAULT_SETTING_VALUE)
            .groupName(DEFAULT_GROUP_NAME)
            .label(DEFAULT_LABEL)
            .sortOrder(DEFAULT_SORT_ORDER)
            .updatedAt(DEFAULT_UPDATED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SiteSetting createUpdatedEntity() {
        return new SiteSetting()
            .settingKey(UPDATED_SETTING_KEY)
            .settingValue(UPDATED_SETTING_VALUE)
            .groupName(UPDATED_GROUP_NAME)
            .label(UPDATED_LABEL)
            .sortOrder(UPDATED_SORT_ORDER)
            .updatedAt(UPDATED_UPDATED_AT);
    }

    @BeforeEach
    void initTest() {
        siteSetting = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSiteSetting != null) {
            siteSettingRepository.delete(insertedSiteSetting);
            insertedSiteSetting = null;
        }
    }

    @Test
    @Transactional
    void createSiteSetting() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the SiteSetting
        SiteSettingDTO siteSettingDTO = siteSettingMapper.toDto(siteSetting);
        var returnedSiteSettingDTO = om.readValue(
            restSiteSettingMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(siteSettingDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SiteSettingDTO.class
        );

        // Validate the SiteSetting in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSiteSetting = siteSettingMapper.toEntity(returnedSiteSettingDTO);
        assertSiteSettingUpdatableFieldsEquals(returnedSiteSetting, getPersistedSiteSetting(returnedSiteSetting));

        insertedSiteSetting = returnedSiteSetting;
    }

    @Test
    @Transactional
    void createSiteSettingWithExistingId() throws Exception {
        // Create the SiteSetting with an existing ID
        siteSetting.setId(1L);
        SiteSettingDTO siteSettingDTO = siteSettingMapper.toDto(siteSetting);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSiteSettingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(siteSettingDTO)))
            .andExpect(status().isBadRequest());

        // Validate the SiteSetting in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkSettingKeyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        siteSetting.setSettingKey(null);

        // Create the SiteSetting, which fails.
        SiteSettingDTO siteSettingDTO = siteSettingMapper.toDto(siteSetting);

        restSiteSettingMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(siteSettingDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSiteSettings() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList
        restSiteSettingMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(siteSetting.getId().intValue())))
            .andExpect(jsonPath("$.[*].settingKey").value(hasItem(DEFAULT_SETTING_KEY)))
            .andExpect(jsonPath("$.[*].settingValue").value(hasItem(DEFAULT_SETTING_VALUE)))
            .andExpect(jsonPath("$.[*].groupName").value(hasItem(DEFAULT_GROUP_NAME)))
            .andExpect(jsonPath("$.[*].label").value(hasItem(DEFAULT_LABEL)))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));
    }

    @Test
    @Transactional
    void getSiteSetting() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get the siteSetting
        restSiteSettingMockMvc
            .perform(get(ENTITY_API_URL_ID, siteSetting.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(siteSetting.getId().intValue()))
            .andExpect(jsonPath("$.settingKey").value(DEFAULT_SETTING_KEY))
            .andExpect(jsonPath("$.settingValue").value(DEFAULT_SETTING_VALUE))
            .andExpect(jsonPath("$.groupName").value(DEFAULT_GROUP_NAME))
            .andExpect(jsonPath("$.label").value(DEFAULT_LABEL))
            .andExpect(jsonPath("$.sortOrder").value(DEFAULT_SORT_ORDER))
            .andExpect(jsonPath("$.updatedAt").value(DEFAULT_UPDATED_AT.toString()));
    }

    @Test
    @Transactional
    void getSiteSettingsByIdFiltering() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        Long id = siteSetting.getId();

        defaultSiteSettingFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultSiteSettingFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultSiteSettingFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySettingKeyIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where settingKey equals to
        defaultSiteSettingFiltering("settingKey.equals=" + DEFAULT_SETTING_KEY, "settingKey.equals=" + UPDATED_SETTING_KEY);
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySettingKeyIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where settingKey in
        defaultSiteSettingFiltering(
            "settingKey.in=" + DEFAULT_SETTING_KEY + "," + UPDATED_SETTING_KEY,
            "settingKey.in=" + UPDATED_SETTING_KEY
        );
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySettingKeyIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where settingKey is not null
        defaultSiteSettingFiltering("settingKey.specified=true", "settingKey.specified=false");
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySettingKeyContainsSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where settingKey contains
        defaultSiteSettingFiltering("settingKey.contains=" + DEFAULT_SETTING_KEY, "settingKey.contains=" + UPDATED_SETTING_KEY);
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySettingKeyNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where settingKey does not contain
        defaultSiteSettingFiltering("settingKey.doesNotContain=" + UPDATED_SETTING_KEY, "settingKey.doesNotContain=" + DEFAULT_SETTING_KEY);
    }

    @Test
    @Transactional
    void getAllSiteSettingsByGroupNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where groupName equals to
        defaultSiteSettingFiltering("groupName.equals=" + DEFAULT_GROUP_NAME, "groupName.equals=" + UPDATED_GROUP_NAME);
    }

    @Test
    @Transactional
    void getAllSiteSettingsByGroupNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where groupName in
        defaultSiteSettingFiltering("groupName.in=" + DEFAULT_GROUP_NAME + "," + UPDATED_GROUP_NAME, "groupName.in=" + UPDATED_GROUP_NAME);
    }

    @Test
    @Transactional
    void getAllSiteSettingsByGroupNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where groupName is not null
        defaultSiteSettingFiltering("groupName.specified=true", "groupName.specified=false");
    }

    @Test
    @Transactional
    void getAllSiteSettingsByGroupNameContainsSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where groupName contains
        defaultSiteSettingFiltering("groupName.contains=" + DEFAULT_GROUP_NAME, "groupName.contains=" + UPDATED_GROUP_NAME);
    }

    @Test
    @Transactional
    void getAllSiteSettingsByGroupNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where groupName does not contain
        defaultSiteSettingFiltering("groupName.doesNotContain=" + UPDATED_GROUP_NAME, "groupName.doesNotContain=" + DEFAULT_GROUP_NAME);
    }

    @Test
    @Transactional
    void getAllSiteSettingsByLabelIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where label equals to
        defaultSiteSettingFiltering("label.equals=" + DEFAULT_LABEL, "label.equals=" + UPDATED_LABEL);
    }

    @Test
    @Transactional
    void getAllSiteSettingsByLabelIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where label in
        defaultSiteSettingFiltering("label.in=" + DEFAULT_LABEL + "," + UPDATED_LABEL, "label.in=" + UPDATED_LABEL);
    }

    @Test
    @Transactional
    void getAllSiteSettingsByLabelIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where label is not null
        defaultSiteSettingFiltering("label.specified=true", "label.specified=false");
    }

    @Test
    @Transactional
    void getAllSiteSettingsByLabelContainsSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where label contains
        defaultSiteSettingFiltering("label.contains=" + DEFAULT_LABEL, "label.contains=" + UPDATED_LABEL);
    }

    @Test
    @Transactional
    void getAllSiteSettingsByLabelNotContainsSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where label does not contain
        defaultSiteSettingFiltering("label.doesNotContain=" + UPDATED_LABEL, "label.doesNotContain=" + DEFAULT_LABEL);
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySortOrderIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where sortOrder equals to
        defaultSiteSettingFiltering("sortOrder.equals=" + DEFAULT_SORT_ORDER, "sortOrder.equals=" + UPDATED_SORT_ORDER);
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySortOrderIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where sortOrder in
        defaultSiteSettingFiltering("sortOrder.in=" + DEFAULT_SORT_ORDER + "," + UPDATED_SORT_ORDER, "sortOrder.in=" + UPDATED_SORT_ORDER);
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySortOrderIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where sortOrder is not null
        defaultSiteSettingFiltering("sortOrder.specified=true", "sortOrder.specified=false");
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySortOrderIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where sortOrder is greater than or equal to
        defaultSiteSettingFiltering(
            "sortOrder.greaterThanOrEqual=" + DEFAULT_SORT_ORDER,
            "sortOrder.greaterThanOrEqual=" + UPDATED_SORT_ORDER
        );
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySortOrderIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where sortOrder is less than or equal to
        defaultSiteSettingFiltering("sortOrder.lessThanOrEqual=" + DEFAULT_SORT_ORDER, "sortOrder.lessThanOrEqual=" + SMALLER_SORT_ORDER);
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySortOrderIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where sortOrder is less than
        defaultSiteSettingFiltering("sortOrder.lessThan=" + UPDATED_SORT_ORDER, "sortOrder.lessThan=" + DEFAULT_SORT_ORDER);
    }

    @Test
    @Transactional
    void getAllSiteSettingsBySortOrderIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where sortOrder is greater than
        defaultSiteSettingFiltering("sortOrder.greaterThan=" + SMALLER_SORT_ORDER, "sortOrder.greaterThan=" + DEFAULT_SORT_ORDER);
    }

    @Test
    @Transactional
    void getAllSiteSettingsByUpdatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where updatedAt equals to
        defaultSiteSettingFiltering("updatedAt.equals=" + DEFAULT_UPDATED_AT, "updatedAt.equals=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllSiteSettingsByUpdatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where updatedAt in
        defaultSiteSettingFiltering("updatedAt.in=" + DEFAULT_UPDATED_AT + "," + UPDATED_UPDATED_AT, "updatedAt.in=" + UPDATED_UPDATED_AT);
    }

    @Test
    @Transactional
    void getAllSiteSettingsByUpdatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        // Get all the siteSettingList where updatedAt is not null
        defaultSiteSettingFiltering("updatedAt.specified=true", "updatedAt.specified=false");
    }

    private void defaultSiteSettingFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultSiteSettingShouldBeFound(shouldBeFound);
        defaultSiteSettingShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultSiteSettingShouldBeFound(String filter) throws Exception {
        restSiteSettingMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(siteSetting.getId().intValue())))
            .andExpect(jsonPath("$.[*].settingKey").value(hasItem(DEFAULT_SETTING_KEY)))
            .andExpect(jsonPath("$.[*].settingValue").value(hasItem(DEFAULT_SETTING_VALUE)))
            .andExpect(jsonPath("$.[*].groupName").value(hasItem(DEFAULT_GROUP_NAME)))
            .andExpect(jsonPath("$.[*].label").value(hasItem(DEFAULT_LABEL)))
            .andExpect(jsonPath("$.[*].sortOrder").value(hasItem(DEFAULT_SORT_ORDER)))
            .andExpect(jsonPath("$.[*].updatedAt").value(hasItem(DEFAULT_UPDATED_AT.toString())));

        // Check, that the count call also returns 1
        restSiteSettingMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultSiteSettingShouldNotBeFound(String filter) throws Exception {
        restSiteSettingMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restSiteSettingMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingSiteSetting() throws Exception {
        // Get the siteSetting
        restSiteSettingMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSiteSetting() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the siteSetting
        SiteSetting updatedSiteSetting = siteSettingRepository.findById(siteSetting.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSiteSetting are not directly saved in db
        em.detach(updatedSiteSetting);
        updatedSiteSetting
            .settingKey(UPDATED_SETTING_KEY)
            .settingValue(UPDATED_SETTING_VALUE)
            .groupName(UPDATED_GROUP_NAME)
            .label(UPDATED_LABEL)
            .sortOrder(UPDATED_SORT_ORDER)
            .updatedAt(UPDATED_UPDATED_AT);
        SiteSettingDTO siteSettingDTO = siteSettingMapper.toDto(updatedSiteSetting);

        restSiteSettingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, siteSettingDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(siteSettingDTO))
            )
            .andExpect(status().isOk());

        // Validate the SiteSetting in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSiteSettingToMatchAllProperties(updatedSiteSetting);
    }

    @Test
    @Transactional
    void putNonExistingSiteSetting() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        siteSetting.setId(longCount.incrementAndGet());

        // Create the SiteSetting
        SiteSettingDTO siteSettingDTO = siteSettingMapper.toDto(siteSetting);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSiteSettingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, siteSettingDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(siteSettingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SiteSetting in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSiteSetting() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        siteSetting.setId(longCount.incrementAndGet());

        // Create the SiteSetting
        SiteSettingDTO siteSettingDTO = siteSettingMapper.toDto(siteSetting);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSiteSettingMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(siteSettingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SiteSetting in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSiteSetting() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        siteSetting.setId(longCount.incrementAndGet());

        // Create the SiteSetting
        SiteSettingDTO siteSettingDTO = siteSettingMapper.toDto(siteSetting);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSiteSettingMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(siteSettingDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SiteSetting in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSiteSettingWithPatch() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the siteSetting using partial update
        SiteSetting partialUpdatedSiteSetting = new SiteSetting();
        partialUpdatedSiteSetting.setId(siteSetting.getId());

        partialUpdatedSiteSetting.settingKey(UPDATED_SETTING_KEY).sortOrder(UPDATED_SORT_ORDER).updatedAt(UPDATED_UPDATED_AT);

        restSiteSettingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSiteSetting.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSiteSetting))
            )
            .andExpect(status().isOk());

        // Validate the SiteSetting in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSiteSettingUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSiteSetting, siteSetting),
            getPersistedSiteSetting(siteSetting)
        );
    }

    @Test
    @Transactional
    void fullUpdateSiteSettingWithPatch() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the siteSetting using partial update
        SiteSetting partialUpdatedSiteSetting = new SiteSetting();
        partialUpdatedSiteSetting.setId(siteSetting.getId());

        partialUpdatedSiteSetting
            .settingKey(UPDATED_SETTING_KEY)
            .settingValue(UPDATED_SETTING_VALUE)
            .groupName(UPDATED_GROUP_NAME)
            .label(UPDATED_LABEL)
            .sortOrder(UPDATED_SORT_ORDER)
            .updatedAt(UPDATED_UPDATED_AT);

        restSiteSettingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSiteSetting.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSiteSetting))
            )
            .andExpect(status().isOk());

        // Validate the SiteSetting in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSiteSettingUpdatableFieldsEquals(partialUpdatedSiteSetting, getPersistedSiteSetting(partialUpdatedSiteSetting));
    }

    @Test
    @Transactional
    void patchNonExistingSiteSetting() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        siteSetting.setId(longCount.incrementAndGet());

        // Create the SiteSetting
        SiteSettingDTO siteSettingDTO = siteSettingMapper.toDto(siteSetting);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSiteSettingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, siteSettingDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(siteSettingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SiteSetting in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSiteSetting() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        siteSetting.setId(longCount.incrementAndGet());

        // Create the SiteSetting
        SiteSettingDTO siteSettingDTO = siteSettingMapper.toDto(siteSetting);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSiteSettingMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(siteSettingDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SiteSetting in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSiteSetting() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        siteSetting.setId(longCount.incrementAndGet());

        // Create the SiteSetting
        SiteSettingDTO siteSettingDTO = siteSettingMapper.toDto(siteSetting);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSiteSettingMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(siteSettingDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SiteSetting in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSiteSetting() throws Exception {
        // Initialize the database
        insertedSiteSetting = siteSettingRepository.saveAndFlush(siteSetting);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the siteSetting
        restSiteSettingMockMvc
            .perform(delete(ENTITY_API_URL_ID, siteSetting.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return siteSettingRepository.count();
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

    protected SiteSetting getPersistedSiteSetting(SiteSetting siteSetting) {
        return siteSettingRepository.findById(siteSetting.getId()).orElseThrow();
    }

    protected void assertPersistedSiteSettingToMatchAllProperties(SiteSetting expectedSiteSetting) {
        assertSiteSettingAllPropertiesEquals(expectedSiteSetting, getPersistedSiteSetting(expectedSiteSetting));
    }

    protected void assertPersistedSiteSettingToMatchUpdatableProperties(SiteSetting expectedSiteSetting) {
        assertSiteSettingAllUpdatablePropertiesEquals(expectedSiteSetting, getPersistedSiteSetting(expectedSiteSetting));
    }
}
