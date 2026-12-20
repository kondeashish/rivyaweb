package com.rivya.web.domain;

import com.rivya.web.domain.enumeration.EnquiryStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Enquiries received from the website contact and product forms.
 */
@Entity
@Table(name = "enquiry")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Enquiry implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be 2 to 100 characters")
    @Pattern(regexp = "^[A-Za-z .']+$", message = "Name can contain only letters, spaces, . and '")
    @Column(name = "name", length = 120, nullable = false)
    private String name;

    @NotBlank(message = "Company is required")
    @Size(max = 150, message = "Company can be at most 150 characters")
    @Column(name = "company", length = 160)
    private String company;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 190, message = "Email can be at most 190 characters")
    @Column(name = "email", length = 190, nullable = false)
    private String email;

    @NotBlank(message = "Mobile is required")
    @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Enter a valid 10-digit mobile number starting with 6, 7, 8 or 9")
    @Column(name = "mobile", length = 25, nullable = false)
    private String mobile;

    @NotBlank(message = "Service required is required")
    @Size(max = 150, message = "Service required can be at most 150 characters")
    @Column(name = "service_required", length = 160)
    private String serviceRequired;

    @NotBlank(message = "Message is required")
    @Size(max = 2000, message = "Message can be at most 2000 characters")
    @Column(name = "message", columnDefinition = "text", nullable = false)
    private String message;

    @Size(max = 255)
    @Column(name = "source_page", length = 255)
    private String sourcePage;

    @NotNull(message = "Consent is required")
    @Column(name = "consent_at", nullable = false)
    private Instant consentAt;

    @Size(max = 64)
    @Column(name = "ip_hash", length = 64)
    private String ipHash;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private EnquiryStatus status;

    @Column(name = "notes", columnDefinition = "text")
    private String notes;

    @Column(name = "email_sent")
    private Boolean emailSent;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private Product product;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Enquiry id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Enquiry name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCompany() {
        return this.company;
    }

    public Enquiry company(String company) {
        this.setCompany(company);
        return this;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getEmail() {
        return this.email;
    }

    public Enquiry email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Enquiry mobile(String mobile) {
        this.setMobile(mobile);
        return this;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getServiceRequired() {
        return this.serviceRequired;
    }

    public Enquiry serviceRequired(String serviceRequired) {
        this.setServiceRequired(serviceRequired);
        return this;
    }

    public void setServiceRequired(String serviceRequired) {
        this.serviceRequired = serviceRequired;
    }

    public String getMessage() {
        return this.message;
    }

    public Enquiry message(String message) {
        this.setMessage(message);
        return this;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSourcePage() {
        return this.sourcePage;
    }

    public Enquiry sourcePage(String sourcePage) {
        this.setSourcePage(sourcePage);
        return this;
    }

    public void setSourcePage(String sourcePage) {
        this.sourcePage = sourcePage;
    }

    public Instant getConsentAt() {
        return this.consentAt;
    }

    public Enquiry consentAt(Instant consentAt) {
        this.setConsentAt(consentAt);
        return this;
    }

    public void setConsentAt(Instant consentAt) {
        this.consentAt = consentAt;
    }

    public String getIpHash() {
        return this.ipHash;
    }

    public Enquiry ipHash(String ipHash) {
        this.setIpHash(ipHash);
        return this;
    }

    public void setIpHash(String ipHash) {
        this.ipHash = ipHash;
    }

    public EnquiryStatus getStatus() {
        return this.status;
    }

    public Enquiry status(EnquiryStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(EnquiryStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return this.notes;
    }

    public Enquiry notes(String notes) {
        this.setNotes(notes);
        return this;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Boolean getEmailSent() {
        return this.emailSent;
    }

    public Enquiry emailSent(Boolean emailSent) {
        this.setEmailSent(emailSent);
        return this;
    }

    public void setEmailSent(Boolean emailSent) {
        this.emailSent = emailSent;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public Enquiry createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Enquiry product(Product product) {
        this.setProduct(product);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Enquiry)) {
            return false;
        }
        return getId() != null && getId().equals(((Enquiry) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Enquiry{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", company='" + getCompany() + "'" +
            ", email='" + getEmail() + "'" +
            ", mobile='" + getMobile() + "'" +
            ", serviceRequired='" + getServiceRequired() + "'" +
            ", message='" + getMessage() + "'" +
            ", sourcePage='" + getSourcePage() + "'" +
            ", consentAt='" + getConsentAt() + "'" +
            ", ipHash='" + getIpHash() + "'" +
            ", status='" + getStatus() + "'" +
            ", notes='" + getNotes() + "'" +
            ", emailSent='" + getEmailSent() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            "}";
    }
}
