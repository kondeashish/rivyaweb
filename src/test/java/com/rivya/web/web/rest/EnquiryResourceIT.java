package com.rivya.web.web.rest;

import static com.rivya.web.domain.EnquiryAsserts.*;
import static com.rivya.web.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rivya.web.IntegrationTest;
import com.rivya.web.domain.Enquiry;
import com.rivya.web.domain.Product;
import com.rivya.web.domain.enumeration.EnquiryStatus;
import com.rivya.web.repository.EnquiryRepository;
import com.rivya.web.service.EnquiryService;
import com.rivya.web.service.dto.EnquiryDTO;
import com.rivya.web.service.mapper.EnquiryMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link EnquiryResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class EnquiryResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_COMPANY = "AAAAAAAAAA";
    private static final String UPDATED_COMPANY = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String DEFAULT_MOBILE = "AAAAAAAAAA";
    private static final String UPDATED_MOBILE = "BBBBBBBBBB";

    private static final String DEFAULT_SERVICE_REQUIRED = "AAAAAAAAAA";
    private static final String UPDATED_SERVICE_REQUIRED = "BBBBBBBBBB";

    private static final String DEFAULT_MESSAGE = "AAAAAAAAAA";
    private static final String UPDATED_MESSAGE = "BBBBBBBBBB";

    private static final String DEFAULT_SOURCE_PAGE = "AAAAAAAAAA";
    private static final String UPDATED_SOURCE_PAGE = "BBBBBBBBBB";

    private static final Instant DEFAULT_CONSENT_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CONSENT_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_IP_HASH = "AAAAAAAAAA";
    private static final String UPDATED_IP_HASH = "BBBBBBBBBB";

    private static final EnquiryStatus DEFAULT_STATUS = EnquiryStatus.NEW;
    private static final EnquiryStatus UPDATED_STATUS = EnquiryStatus.IN_PROGRESS;

    private static final String DEFAULT_NOTES = "AAAAAAAAAA";
    private static final String UPDATED_NOTES = "BBBBBBBBBB";

    private static final Boolean DEFAULT_EMAIL_SENT = false;
    private static final Boolean UPDATED_EMAIL_SENT = true;

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/enquiries";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EnquiryRepository enquiryRepository;

    @Mock
    private EnquiryRepository enquiryRepositoryMock;

    @Autowired
    private EnquiryMapper enquiryMapper;

    @Mock
    private EnquiryService enquiryServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restEnquiryMockMvc;

    private Enquiry enquiry;

    private Enquiry insertedEnquiry;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Enquiry createEntity() {
        return new Enquiry()
            .name(DEFAULT_NAME)
            .company(DEFAULT_COMPANY)
            .email(DEFAULT_EMAIL)
            .mobile(DEFAULT_MOBILE)
            .serviceRequired(DEFAULT_SERVICE_REQUIRED)
            .message(DEFAULT_MESSAGE)
            .sourcePage(DEFAULT_SOURCE_PAGE)
            .consentAt(DEFAULT_CONSENT_AT)
            .ipHash(DEFAULT_IP_HASH)
            .status(DEFAULT_STATUS)
            .notes(DEFAULT_NOTES)
            .emailSent(DEFAULT_EMAIL_SENT)
            .createdAt(DEFAULT_CREATED_AT);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Enquiry createUpdatedEntity() {
        return new Enquiry()
            .name(UPDATED_NAME)
            .company(UPDATED_COMPANY)
            .email(UPDATED_EMAIL)
            .mobile(UPDATED_MOBILE)
            .serviceRequired(UPDATED_SERVICE_REQUIRED)
            .message(UPDATED_MESSAGE)
            .sourcePage(UPDATED_SOURCE_PAGE)
            .consentAt(UPDATED_CONSENT_AT)
            .ipHash(UPDATED_IP_HASH)
            .status(UPDATED_STATUS)
            .notes(UPDATED_NOTES)
            .emailSent(UPDATED_EMAIL_SENT)
            .createdAt(UPDATED_CREATED_AT);
    }

    @BeforeEach
    void initTest() {
        enquiry = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedEnquiry != null) {
            enquiryRepository.delete(insertedEnquiry);
            insertedEnquiry = null;
        }
    }

    @Test
    @Transactional
    void createEnquiry() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Enquiry
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);
        var returnedEnquiryDTO = om.readValue(
            restEnquiryMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enquiryDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            EnquiryDTO.class
        );

        // Validate the Enquiry in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedEnquiry = enquiryMapper.toEntity(returnedEnquiryDTO);
        assertEnquiryUpdatableFieldsEquals(returnedEnquiry, getPersistedEnquiry(returnedEnquiry));

        insertedEnquiry = returnedEnquiry;
    }

    @Test
    @Transactional
    void createEnquiryWithExistingId() throws Exception {
        // Create the Enquiry with an existing ID
        enquiry.setId(1L);
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restEnquiryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enquiryDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Enquiry in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        enquiry.setName(null);

        // Create the Enquiry, which fails.
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        restEnquiryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enquiryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        enquiry.setEmail(null);

        // Create the Enquiry, which fails.
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        restEnquiryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enquiryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkMobileIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        enquiry.setMobile(null);

        // Create the Enquiry, which fails.
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        restEnquiryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enquiryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkConsentAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        enquiry.setConsentAt(null);

        // Create the Enquiry, which fails.
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        restEnquiryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enquiryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        enquiry.setStatus(null);

        // Create the Enquiry, which fails.
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        restEnquiryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enquiryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCreatedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        enquiry.setCreatedAt(null);

        // Create the Enquiry, which fails.
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        restEnquiryMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enquiryDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllEnquiries() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList
        restEnquiryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(enquiry.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].company").value(hasItem(DEFAULT_COMPANY)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].mobile").value(hasItem(DEFAULT_MOBILE)))
            .andExpect(jsonPath("$.[*].serviceRequired").value(hasItem(DEFAULT_SERVICE_REQUIRED)))
            .andExpect(jsonPath("$.[*].message").value(hasItem(DEFAULT_MESSAGE)))
            .andExpect(jsonPath("$.[*].sourcePage").value(hasItem(DEFAULT_SOURCE_PAGE)))
            .andExpect(jsonPath("$.[*].consentAt").value(hasItem(DEFAULT_CONSENT_AT.toString())))
            .andExpect(jsonPath("$.[*].ipHash").value(hasItem(DEFAULT_IP_HASH)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].emailSent").value(hasItem(DEFAULT_EMAIL_SENT)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllEnquiriesWithEagerRelationshipsIsEnabled() throws Exception {
        when(enquiryServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restEnquiryMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(enquiryServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllEnquiriesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(enquiryServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restEnquiryMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(enquiryRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getEnquiry() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get the enquiry
        restEnquiryMockMvc
            .perform(get(ENTITY_API_URL_ID, enquiry.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(enquiry.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.company").value(DEFAULT_COMPANY))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL))
            .andExpect(jsonPath("$.mobile").value(DEFAULT_MOBILE))
            .andExpect(jsonPath("$.serviceRequired").value(DEFAULT_SERVICE_REQUIRED))
            .andExpect(jsonPath("$.message").value(DEFAULT_MESSAGE))
            .andExpect(jsonPath("$.sourcePage").value(DEFAULT_SOURCE_PAGE))
            .andExpect(jsonPath("$.consentAt").value(DEFAULT_CONSENT_AT.toString()))
            .andExpect(jsonPath("$.ipHash").value(DEFAULT_IP_HASH))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.notes").value(DEFAULT_NOTES))
            .andExpect(jsonPath("$.emailSent").value(DEFAULT_EMAIL_SENT))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()));
    }

    @Test
    @Transactional
    void getEnquiriesByIdFiltering() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        Long id = enquiry.getId();

        defaultEnquiryFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultEnquiryFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultEnquiryFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllEnquiriesByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where name equals to
        defaultEnquiryFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllEnquiriesByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where name in
        defaultEnquiryFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllEnquiriesByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where name is not null
        defaultEnquiryFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllEnquiriesByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where name contains
        defaultEnquiryFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllEnquiriesByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where name does not contain
        defaultEnquiryFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllEnquiriesByCompanyIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where company equals to
        defaultEnquiryFiltering("company.equals=" + DEFAULT_COMPANY, "company.equals=" + UPDATED_COMPANY);
    }

    @Test
    @Transactional
    void getAllEnquiriesByCompanyIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where company in
        defaultEnquiryFiltering("company.in=" + DEFAULT_COMPANY + "," + UPDATED_COMPANY, "company.in=" + UPDATED_COMPANY);
    }

    @Test
    @Transactional
    void getAllEnquiriesByCompanyIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where company is not null
        defaultEnquiryFiltering("company.specified=true", "company.specified=false");
    }

    @Test
    @Transactional
    void getAllEnquiriesByCompanyContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where company contains
        defaultEnquiryFiltering("company.contains=" + DEFAULT_COMPANY, "company.contains=" + UPDATED_COMPANY);
    }

    @Test
    @Transactional
    void getAllEnquiriesByCompanyNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where company does not contain
        defaultEnquiryFiltering("company.doesNotContain=" + UPDATED_COMPANY, "company.doesNotContain=" + DEFAULT_COMPANY);
    }

    @Test
    @Transactional
    void getAllEnquiriesByEmailIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where email equals to
        defaultEnquiryFiltering("email.equals=" + DEFAULT_EMAIL, "email.equals=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllEnquiriesByEmailIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where email in
        defaultEnquiryFiltering("email.in=" + DEFAULT_EMAIL + "," + UPDATED_EMAIL, "email.in=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllEnquiriesByEmailIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where email is not null
        defaultEnquiryFiltering("email.specified=true", "email.specified=false");
    }

    @Test
    @Transactional
    void getAllEnquiriesByEmailContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where email contains
        defaultEnquiryFiltering("email.contains=" + DEFAULT_EMAIL, "email.contains=" + UPDATED_EMAIL);
    }

    @Test
    @Transactional
    void getAllEnquiriesByEmailNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where email does not contain
        defaultEnquiryFiltering("email.doesNotContain=" + UPDATED_EMAIL, "email.doesNotContain=" + DEFAULT_EMAIL);
    }

    @Test
    @Transactional
    void getAllEnquiriesByMobileIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where mobile equals to
        defaultEnquiryFiltering("mobile.equals=" + DEFAULT_MOBILE, "mobile.equals=" + UPDATED_MOBILE);
    }

    @Test
    @Transactional
    void getAllEnquiriesByMobileIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where mobile in
        defaultEnquiryFiltering("mobile.in=" + DEFAULT_MOBILE + "," + UPDATED_MOBILE, "mobile.in=" + UPDATED_MOBILE);
    }

    @Test
    @Transactional
    void getAllEnquiriesByMobileIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where mobile is not null
        defaultEnquiryFiltering("mobile.specified=true", "mobile.specified=false");
    }

    @Test
    @Transactional
    void getAllEnquiriesByMobileContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where mobile contains
        defaultEnquiryFiltering("mobile.contains=" + DEFAULT_MOBILE, "mobile.contains=" + UPDATED_MOBILE);
    }

    @Test
    @Transactional
    void getAllEnquiriesByMobileNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where mobile does not contain
        defaultEnquiryFiltering("mobile.doesNotContain=" + UPDATED_MOBILE, "mobile.doesNotContain=" + DEFAULT_MOBILE);
    }

    @Test
    @Transactional
    void getAllEnquiriesByServiceRequiredIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where serviceRequired equals to
        defaultEnquiryFiltering("serviceRequired.equals=" + DEFAULT_SERVICE_REQUIRED, "serviceRequired.equals=" + UPDATED_SERVICE_REQUIRED);
    }

    @Test
    @Transactional
    void getAllEnquiriesByServiceRequiredIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where serviceRequired in
        defaultEnquiryFiltering(
            "serviceRequired.in=" + DEFAULT_SERVICE_REQUIRED + "," + UPDATED_SERVICE_REQUIRED,
            "serviceRequired.in=" + UPDATED_SERVICE_REQUIRED
        );
    }

    @Test
    @Transactional
    void getAllEnquiriesByServiceRequiredIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where serviceRequired is not null
        defaultEnquiryFiltering("serviceRequired.specified=true", "serviceRequired.specified=false");
    }

    @Test
    @Transactional
    void getAllEnquiriesByServiceRequiredContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where serviceRequired contains
        defaultEnquiryFiltering(
            "serviceRequired.contains=" + DEFAULT_SERVICE_REQUIRED,
            "serviceRequired.contains=" + UPDATED_SERVICE_REQUIRED
        );
    }

    @Test
    @Transactional
    void getAllEnquiriesByServiceRequiredNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where serviceRequired does not contain
        defaultEnquiryFiltering(
            "serviceRequired.doesNotContain=" + UPDATED_SERVICE_REQUIRED,
            "serviceRequired.doesNotContain=" + DEFAULT_SERVICE_REQUIRED
        );
    }

    @Test
    @Transactional
    void getAllEnquiriesBySourcePageIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where sourcePage equals to
        defaultEnquiryFiltering("sourcePage.equals=" + DEFAULT_SOURCE_PAGE, "sourcePage.equals=" + UPDATED_SOURCE_PAGE);
    }

    @Test
    @Transactional
    void getAllEnquiriesBySourcePageIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where sourcePage in
        defaultEnquiryFiltering("sourcePage.in=" + DEFAULT_SOURCE_PAGE + "," + UPDATED_SOURCE_PAGE, "sourcePage.in=" + UPDATED_SOURCE_PAGE);
    }

    @Test
    @Transactional
    void getAllEnquiriesBySourcePageIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where sourcePage is not null
        defaultEnquiryFiltering("sourcePage.specified=true", "sourcePage.specified=false");
    }

    @Test
    @Transactional
    void getAllEnquiriesBySourcePageContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where sourcePage contains
        defaultEnquiryFiltering("sourcePage.contains=" + DEFAULT_SOURCE_PAGE, "sourcePage.contains=" + UPDATED_SOURCE_PAGE);
    }

    @Test
    @Transactional
    void getAllEnquiriesBySourcePageNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where sourcePage does not contain
        defaultEnquiryFiltering("sourcePage.doesNotContain=" + UPDATED_SOURCE_PAGE, "sourcePage.doesNotContain=" + DEFAULT_SOURCE_PAGE);
    }

    @Test
    @Transactional
    void getAllEnquiriesByConsentAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where consentAt equals to
        defaultEnquiryFiltering("consentAt.equals=" + DEFAULT_CONSENT_AT, "consentAt.equals=" + UPDATED_CONSENT_AT);
    }

    @Test
    @Transactional
    void getAllEnquiriesByConsentAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where consentAt in
        defaultEnquiryFiltering("consentAt.in=" + DEFAULT_CONSENT_AT + "," + UPDATED_CONSENT_AT, "consentAt.in=" + UPDATED_CONSENT_AT);
    }

    @Test
    @Transactional
    void getAllEnquiriesByConsentAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where consentAt is not null
        defaultEnquiryFiltering("consentAt.specified=true", "consentAt.specified=false");
    }

    @Test
    @Transactional
    void getAllEnquiriesByIpHashIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where ipHash equals to
        defaultEnquiryFiltering("ipHash.equals=" + DEFAULT_IP_HASH, "ipHash.equals=" + UPDATED_IP_HASH);
    }

    @Test
    @Transactional
    void getAllEnquiriesByIpHashIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where ipHash in
        defaultEnquiryFiltering("ipHash.in=" + DEFAULT_IP_HASH + "," + UPDATED_IP_HASH, "ipHash.in=" + UPDATED_IP_HASH);
    }

    @Test
    @Transactional
    void getAllEnquiriesByIpHashIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where ipHash is not null
        defaultEnquiryFiltering("ipHash.specified=true", "ipHash.specified=false");
    }

    @Test
    @Transactional
    void getAllEnquiriesByIpHashContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where ipHash contains
        defaultEnquiryFiltering("ipHash.contains=" + DEFAULT_IP_HASH, "ipHash.contains=" + UPDATED_IP_HASH);
    }

    @Test
    @Transactional
    void getAllEnquiriesByIpHashNotContainsSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where ipHash does not contain
        defaultEnquiryFiltering("ipHash.doesNotContain=" + UPDATED_IP_HASH, "ipHash.doesNotContain=" + DEFAULT_IP_HASH);
    }

    @Test
    @Transactional
    void getAllEnquiriesByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where status equals to
        defaultEnquiryFiltering("status.equals=" + DEFAULT_STATUS, "status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllEnquiriesByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where status in
        defaultEnquiryFiltering("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS, "status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllEnquiriesByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where status is not null
        defaultEnquiryFiltering("status.specified=true", "status.specified=false");
    }

    @Test
    @Transactional
    void getAllEnquiriesByEmailSentIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where emailSent equals to
        defaultEnquiryFiltering("emailSent.equals=" + DEFAULT_EMAIL_SENT, "emailSent.equals=" + UPDATED_EMAIL_SENT);
    }

    @Test
    @Transactional
    void getAllEnquiriesByEmailSentIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where emailSent in
        defaultEnquiryFiltering("emailSent.in=" + DEFAULT_EMAIL_SENT + "," + UPDATED_EMAIL_SENT, "emailSent.in=" + UPDATED_EMAIL_SENT);
    }

    @Test
    @Transactional
    void getAllEnquiriesByEmailSentIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where emailSent is not null
        defaultEnquiryFiltering("emailSent.specified=true", "emailSent.specified=false");
    }

    @Test
    @Transactional
    void getAllEnquiriesByCreatedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where createdAt equals to
        defaultEnquiryFiltering("createdAt.equals=" + DEFAULT_CREATED_AT, "createdAt.equals=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllEnquiriesByCreatedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where createdAt in
        defaultEnquiryFiltering("createdAt.in=" + DEFAULT_CREATED_AT + "," + UPDATED_CREATED_AT, "createdAt.in=" + UPDATED_CREATED_AT);
    }

    @Test
    @Transactional
    void getAllEnquiriesByCreatedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        // Get all the enquiryList where createdAt is not null
        defaultEnquiryFiltering("createdAt.specified=true", "createdAt.specified=false");
    }

    @Test
    @Transactional
    void getAllEnquiriesByProductIsEqualToSomething() throws Exception {
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            enquiryRepository.saveAndFlush(enquiry);
            product = ProductResourceIT.createEntity();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        em.persist(product);
        em.flush();
        enquiry.setProduct(product);
        enquiryRepository.saveAndFlush(enquiry);
        Long productId = product.getId();
        // Get all the enquiryList where product equals to productId
        defaultEnquiryShouldBeFound("productId.equals=" + productId);

        // Get all the enquiryList where product equals to (productId + 1)
        defaultEnquiryShouldNotBeFound("productId.equals=" + (productId + 1));
    }

    private void defaultEnquiryFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultEnquiryShouldBeFound(shouldBeFound);
        defaultEnquiryShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultEnquiryShouldBeFound(String filter) throws Exception {
        restEnquiryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(enquiry.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].company").value(hasItem(DEFAULT_COMPANY)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)))
            .andExpect(jsonPath("$.[*].mobile").value(hasItem(DEFAULT_MOBILE)))
            .andExpect(jsonPath("$.[*].serviceRequired").value(hasItem(DEFAULT_SERVICE_REQUIRED)))
            .andExpect(jsonPath("$.[*].message").value(hasItem(DEFAULT_MESSAGE)))
            .andExpect(jsonPath("$.[*].sourcePage").value(hasItem(DEFAULT_SOURCE_PAGE)))
            .andExpect(jsonPath("$.[*].consentAt").value(hasItem(DEFAULT_CONSENT_AT.toString())))
            .andExpect(jsonPath("$.[*].ipHash").value(hasItem(DEFAULT_IP_HASH)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].notes").value(hasItem(DEFAULT_NOTES)))
            .andExpect(jsonPath("$.[*].emailSent").value(hasItem(DEFAULT_EMAIL_SENT)))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));

        // Check, that the count call also returns 1
        restEnquiryMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultEnquiryShouldNotBeFound(String filter) throws Exception {
        restEnquiryMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restEnquiryMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingEnquiry() throws Exception {
        // Get the enquiry
        restEnquiryMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingEnquiry() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the enquiry
        Enquiry updatedEnquiry = enquiryRepository.findById(enquiry.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedEnquiry are not directly saved in db
        em.detach(updatedEnquiry);
        updatedEnquiry
            .name(UPDATED_NAME)
            .company(UPDATED_COMPANY)
            .email(UPDATED_EMAIL)
            .mobile(UPDATED_MOBILE)
            .serviceRequired(UPDATED_SERVICE_REQUIRED)
            .message(UPDATED_MESSAGE)
            .sourcePage(UPDATED_SOURCE_PAGE)
            .consentAt(UPDATED_CONSENT_AT)
            .ipHash(UPDATED_IP_HASH)
            .status(UPDATED_STATUS)
            .notes(UPDATED_NOTES)
            .emailSent(UPDATED_EMAIL_SENT)
            .createdAt(UPDATED_CREATED_AT);
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(updatedEnquiry);

        restEnquiryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, enquiryDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enquiryDTO))
            )
            .andExpect(status().isOk());

        // Validate the Enquiry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEnquiryToMatchAllProperties(updatedEnquiry);
    }

    @Test
    @Transactional
    void putNonExistingEnquiry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enquiry.setId(longCount.incrementAndGet());

        // Create the Enquiry
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEnquiryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, enquiryDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enquiryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Enquiry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchEnquiry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enquiry.setId(longCount.incrementAndGet());

        // Create the Enquiry
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEnquiryMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(enquiryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Enquiry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamEnquiry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enquiry.setId(longCount.incrementAndGet());

        // Create the Enquiry
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEnquiryMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(enquiryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Enquiry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateEnquiryWithPatch() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the enquiry using partial update
        Enquiry partialUpdatedEnquiry = new Enquiry();
        partialUpdatedEnquiry.setId(enquiry.getId());

        partialUpdatedEnquiry
            .name(UPDATED_NAME)
            .email(UPDATED_EMAIL)
            .mobile(UPDATED_MOBILE)
            .serviceRequired(UPDATED_SERVICE_REQUIRED)
            .sourcePage(UPDATED_SOURCE_PAGE)
            .ipHash(UPDATED_IP_HASH)
            .status(UPDATED_STATUS)
            .notes(UPDATED_NOTES)
            .emailSent(UPDATED_EMAIL_SENT);

        restEnquiryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEnquiry.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEnquiry))
            )
            .andExpect(status().isOk());

        // Validate the Enquiry in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEnquiryUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedEnquiry, enquiry), getPersistedEnquiry(enquiry));
    }

    @Test
    @Transactional
    void fullUpdateEnquiryWithPatch() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the enquiry using partial update
        Enquiry partialUpdatedEnquiry = new Enquiry();
        partialUpdatedEnquiry.setId(enquiry.getId());

        partialUpdatedEnquiry
            .name(UPDATED_NAME)
            .company(UPDATED_COMPANY)
            .email(UPDATED_EMAIL)
            .mobile(UPDATED_MOBILE)
            .serviceRequired(UPDATED_SERVICE_REQUIRED)
            .message(UPDATED_MESSAGE)
            .sourcePage(UPDATED_SOURCE_PAGE)
            .consentAt(UPDATED_CONSENT_AT)
            .ipHash(UPDATED_IP_HASH)
            .status(UPDATED_STATUS)
            .notes(UPDATED_NOTES)
            .emailSent(UPDATED_EMAIL_SENT)
            .createdAt(UPDATED_CREATED_AT);

        restEnquiryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedEnquiry.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedEnquiry))
            )
            .andExpect(status().isOk());

        // Validate the Enquiry in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEnquiryUpdatableFieldsEquals(partialUpdatedEnquiry, getPersistedEnquiry(partialUpdatedEnquiry));
    }

    @Test
    @Transactional
    void patchNonExistingEnquiry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enquiry.setId(longCount.incrementAndGet());

        // Create the Enquiry
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restEnquiryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, enquiryDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(enquiryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Enquiry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchEnquiry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enquiry.setId(longCount.incrementAndGet());

        // Create the Enquiry
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEnquiryMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(enquiryDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Enquiry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamEnquiry() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        enquiry.setId(longCount.incrementAndGet());

        // Create the Enquiry
        EnquiryDTO enquiryDTO = enquiryMapper.toDto(enquiry);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restEnquiryMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(enquiryDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Enquiry in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteEnquiry() throws Exception {
        // Initialize the database
        insertedEnquiry = enquiryRepository.saveAndFlush(enquiry);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the enquiry
        restEnquiryMockMvc
            .perform(delete(ENTITY_API_URL_ID, enquiry.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return enquiryRepository.count();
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

    protected Enquiry getPersistedEnquiry(Enquiry enquiry) {
        return enquiryRepository.findById(enquiry.getId()).orElseThrow();
    }

    protected void assertPersistedEnquiryToMatchAllProperties(Enquiry expectedEnquiry) {
        assertEnquiryAllPropertiesEquals(expectedEnquiry, getPersistedEnquiry(expectedEnquiry));
    }

    protected void assertPersistedEnquiryToMatchUpdatableProperties(Enquiry expectedEnquiry) {
        assertEnquiryAllUpdatablePropertiesEquals(expectedEnquiry, getPersistedEnquiry(expectedEnquiry));
    }
}
