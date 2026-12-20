package com.rivya.web.service.dto;

import com.rivya.web.domain.enumeration.EnquiryStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.rivya.web.domain.Enquiry} entity.
 */
@Schema(description = "Enquiries received from the website contact and product forms.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class EnquiryDTO implements Serializable {

    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be 2 to 100 characters")
    @Pattern(regexp = "^[A-Za-z .']+$", message = "Name can contain only letters, spaces, . and '")
    private String name;

    @Size(max = 150, message = "Company can be at most 150 characters")
    private String company;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 190, message = "Email can be at most 190 characters")
    private String email;

    @NotBlank(message = "Mobile is required")
    @Pattern(regexp = "^(\\+91)?[6-9][0-9]{9}$", message = "Enter a valid 10-digit Indian mobile number")
    private String mobile;

    @NotBlank(message = "Service required is required")
    @Size(max = 150, message = "Service required can be at most 150 characters")
    private String serviceRequired;

    @NotBlank(message = "Message is required")
    @Size(max = 2000, message = "Message can be at most 2000 characters")
    @Lob
    private String message;

    @Size(max = 255)
    private String sourcePage;

    @NotNull(message = "Consent is required")
    private Instant consentAt;

    @Size(max = 64)
    private String ipHash;

    @NotNull
    private EnquiryStatus status;

    @Lob
    private String notes;

    private Boolean emailSent;

    @NotNull
    private Instant createdAt;

    private ProductDTO product;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getServiceRequired() {
        return serviceRequired;
    }

    public void setServiceRequired(String serviceRequired) {
        this.serviceRequired = serviceRequired;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSourcePage() {
        return sourcePage;
    }

    public void setSourcePage(String sourcePage) {
        this.sourcePage = sourcePage;
    }

    public Instant getConsentAt() {
        return consentAt;
    }

    public void setConsentAt(Instant consentAt) {
        this.consentAt = consentAt;
    }

    public String getIpHash() {
        return ipHash;
    }

    public void setIpHash(String ipHash) {
        this.ipHash = ipHash;
    }

    public EnquiryStatus getStatus() {
        return status;
    }

    public void setStatus(EnquiryStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Boolean getEmailSent() {
        return emailSent;
    }

    public void setEmailSent(Boolean emailSent) {
        this.emailSent = emailSent;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public ProductDTO getProduct() {
        return product;
    }

    public void setProduct(ProductDTO product) {
        this.product = product;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EnquiryDTO)) {
            return false;
        }

        EnquiryDTO enquiryDTO = (EnquiryDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, enquiryDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "EnquiryDTO{" +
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
            ", product=" + getProduct() +
            "}";
    }
}
