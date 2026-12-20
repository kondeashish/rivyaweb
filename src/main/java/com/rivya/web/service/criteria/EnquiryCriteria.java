package com.rivya.web.service.criteria;

import com.rivya.web.domain.enumeration.EnquiryStatus;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.rivya.web.domain.Enquiry} entity. This class is used
 * in {@link com.rivya.web.web.rest.EnquiryResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /enquiries?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EnquiryCriteria implements Serializable, Criteria {

    /**
     * Class for filtering EnquiryStatus
     */
    public static class EnquiryStatusFilter extends Filter<EnquiryStatus> {

        public EnquiryStatusFilter() {}

        public EnquiryStatusFilter(EnquiryStatusFilter filter) {
            super(filter);
        }

        @Override
        public EnquiryStatusFilter copy() {
            return new EnquiryStatusFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter name;

    private StringFilter company;

    private StringFilter email;

    private StringFilter mobile;

    private StringFilter serviceRequired;

    private StringFilter sourcePage;

    private InstantFilter consentAt;

    private StringFilter ipHash;

    private EnquiryStatusFilter status;

    private BooleanFilter emailSent;

    private InstantFilter createdAt;

    private LongFilter productId;

    private Boolean distinct;

    public EnquiryCriteria() {}

    public EnquiryCriteria(EnquiryCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.name = other.optionalName().map(StringFilter::copy).orElse(null);
        this.company = other.optionalCompany().map(StringFilter::copy).orElse(null);
        this.email = other.optionalEmail().map(StringFilter::copy).orElse(null);
        this.mobile = other.optionalMobile().map(StringFilter::copy).orElse(null);
        this.serviceRequired = other.optionalServiceRequired().map(StringFilter::copy).orElse(null);
        this.sourcePage = other.optionalSourcePage().map(StringFilter::copy).orElse(null);
        this.consentAt = other.optionalConsentAt().map(InstantFilter::copy).orElse(null);
        this.ipHash = other.optionalIpHash().map(StringFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(EnquiryStatusFilter::copy).orElse(null);
        this.emailSent = other.optionalEmailSent().map(BooleanFilter::copy).orElse(null);
        this.createdAt = other.optionalCreatedAt().map(InstantFilter::copy).orElse(null);
        this.productId = other.optionalProductId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public EnquiryCriteria copy() {
        return new EnquiryCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getName() {
        return name;
    }

    public Optional<StringFilter> optionalName() {
        return Optional.ofNullable(name);
    }

    public StringFilter name() {
        if (name == null) {
            setName(new StringFilter());
        }
        return name;
    }

    public void setName(StringFilter name) {
        this.name = name;
    }

    public StringFilter getCompany() {
        return company;
    }

    public Optional<StringFilter> optionalCompany() {
        return Optional.ofNullable(company);
    }

    public StringFilter company() {
        if (company == null) {
            setCompany(new StringFilter());
        }
        return company;
    }

    public void setCompany(StringFilter company) {
        this.company = company;
    }

    public StringFilter getEmail() {
        return email;
    }

    public Optional<StringFilter> optionalEmail() {
        return Optional.ofNullable(email);
    }

    public StringFilter email() {
        if (email == null) {
            setEmail(new StringFilter());
        }
        return email;
    }

    public void setEmail(StringFilter email) {
        this.email = email;
    }

    public StringFilter getMobile() {
        return mobile;
    }

    public Optional<StringFilter> optionalMobile() {
        return Optional.ofNullable(mobile);
    }

    public StringFilter mobile() {
        if (mobile == null) {
            setMobile(new StringFilter());
        }
        return mobile;
    }

    public void setMobile(StringFilter mobile) {
        this.mobile = mobile;
    }

    public StringFilter getServiceRequired() {
        return serviceRequired;
    }

    public Optional<StringFilter> optionalServiceRequired() {
        return Optional.ofNullable(serviceRequired);
    }

    public StringFilter serviceRequired() {
        if (serviceRequired == null) {
            setServiceRequired(new StringFilter());
        }
        return serviceRequired;
    }

    public void setServiceRequired(StringFilter serviceRequired) {
        this.serviceRequired = serviceRequired;
    }

    public StringFilter getSourcePage() {
        return sourcePage;
    }

    public Optional<StringFilter> optionalSourcePage() {
        return Optional.ofNullable(sourcePage);
    }

    public StringFilter sourcePage() {
        if (sourcePage == null) {
            setSourcePage(new StringFilter());
        }
        return sourcePage;
    }

    public void setSourcePage(StringFilter sourcePage) {
        this.sourcePage = sourcePage;
    }

    public InstantFilter getConsentAt() {
        return consentAt;
    }

    public Optional<InstantFilter> optionalConsentAt() {
        return Optional.ofNullable(consentAt);
    }

    public InstantFilter consentAt() {
        if (consentAt == null) {
            setConsentAt(new InstantFilter());
        }
        return consentAt;
    }

    public void setConsentAt(InstantFilter consentAt) {
        this.consentAt = consentAt;
    }

    public StringFilter getIpHash() {
        return ipHash;
    }

    public Optional<StringFilter> optionalIpHash() {
        return Optional.ofNullable(ipHash);
    }

    public StringFilter ipHash() {
        if (ipHash == null) {
            setIpHash(new StringFilter());
        }
        return ipHash;
    }

    public void setIpHash(StringFilter ipHash) {
        this.ipHash = ipHash;
    }

    public EnquiryStatusFilter getStatus() {
        return status;
    }

    public Optional<EnquiryStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public EnquiryStatusFilter status() {
        if (status == null) {
            setStatus(new EnquiryStatusFilter());
        }
        return status;
    }

    public void setStatus(EnquiryStatusFilter status) {
        this.status = status;
    }

    public BooleanFilter getEmailSent() {
        return emailSent;
    }

    public Optional<BooleanFilter> optionalEmailSent() {
        return Optional.ofNullable(emailSent);
    }

    public BooleanFilter emailSent() {
        if (emailSent == null) {
            setEmailSent(new BooleanFilter());
        }
        return emailSent;
    }

    public void setEmailSent(BooleanFilter emailSent) {
        this.emailSent = emailSent;
    }

    public InstantFilter getCreatedAt() {
        return createdAt;
    }

    public Optional<InstantFilter> optionalCreatedAt() {
        return Optional.ofNullable(createdAt);
    }

    public InstantFilter createdAt() {
        if (createdAt == null) {
            setCreatedAt(new InstantFilter());
        }
        return createdAt;
    }

    public void setCreatedAt(InstantFilter createdAt) {
        this.createdAt = createdAt;
    }

    public LongFilter getProductId() {
        return productId;
    }

    public Optional<LongFilter> optionalProductId() {
        return Optional.ofNullable(productId);
    }

    public LongFilter productId() {
        if (productId == null) {
            setProductId(new LongFilter());
        }
        return productId;
    }

    public void setProductId(LongFilter productId) {
        this.productId = productId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final EnquiryCriteria that = (EnquiryCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(name, that.name) &&
            Objects.equals(company, that.company) &&
            Objects.equals(email, that.email) &&
            Objects.equals(mobile, that.mobile) &&
            Objects.equals(serviceRequired, that.serviceRequired) &&
            Objects.equals(sourcePage, that.sourcePage) &&
            Objects.equals(consentAt, that.consentAt) &&
            Objects.equals(ipHash, that.ipHash) &&
            Objects.equals(status, that.status) &&
            Objects.equals(emailSent, that.emailSent) &&
            Objects.equals(createdAt, that.createdAt) &&
            Objects.equals(productId, that.productId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            name,
            company,
            email,
            mobile,
            serviceRequired,
            sourcePage,
            consentAt,
            ipHash,
            status,
            emailSent,
            createdAt,
            productId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EnquiryCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalName().map(f -> "name=" + f + ", ").orElse("") +
            optionalCompany().map(f -> "company=" + f + ", ").orElse("") +
            optionalEmail().map(f -> "email=" + f + ", ").orElse("") +
            optionalMobile().map(f -> "mobile=" + f + ", ").orElse("") +
            optionalServiceRequired().map(f -> "serviceRequired=" + f + ", ").orElse("") +
            optionalSourcePage().map(f -> "sourcePage=" + f + ", ").orElse("") +
            optionalConsentAt().map(f -> "consentAt=" + f + ", ").orElse("") +
            optionalIpHash().map(f -> "ipHash=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalEmailSent().map(f -> "emailSent=" + f + ", ").orElse("") +
            optionalCreatedAt().map(f -> "createdAt=" + f + ", ").orElse("") +
            optionalProductId().map(f -> "productId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
