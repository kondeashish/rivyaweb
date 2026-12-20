package com.rivya.web.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.rivya.web.domain.ServiceOffering} entity.
 */
@Schema(
    description = "A service shown on the Services pages. Body is Markdown; offerings are one per line, shown under offeringsTitle (e.g. \"Key offerings\")."
)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ServiceOfferingDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 160)
    private String title;

    @NotNull
    @Size(max = 120)
    @Pattern(regexp = "^[a-z0-9-]+$")
    private String slug;

    @NotNull
    @Size(max = 400)
    private String summary;

    @Lob
    private String body;

    @Lob
    private String offerings;

    @Size(max = 80)
    private String offeringsTitle;

    @Size(max = 40)
    private String icon;

    @Size(max = 300)
    private String metaDescription;

    private Integer sortOrder;

    @NotNull
    private Boolean published;

    private Instant updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getOfferings() {
        return offerings;
    }

    public void setOfferings(String offerings) {
        this.offerings = offerings;
    }

    public String getOfferingsTitle() {
        return offeringsTitle;
    }

    public void setOfferingsTitle(String offeringsTitle) {
        this.offeringsTitle = offeringsTitle;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getMetaDescription() {
        return metaDescription;
    }

    public void setMetaDescription(String metaDescription) {
        this.metaDescription = metaDescription;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Boolean getPublished() {
        return published;
    }

    public void setPublished(Boolean published) {
        this.published = published;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ServiceOfferingDTO)) {
            return false;
        }

        ServiceOfferingDTO serviceOfferingDTO = (ServiceOfferingDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, serviceOfferingDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ServiceOfferingDTO{" +
            "id=" + getId() +
            ", title='" + getTitle() + "'" +
            ", slug='" + getSlug() + "'" +
            ", summary='" + getSummary() + "'" +
            ", body='" + getBody() + "'" +
            ", offerings='" + getOfferings() + "'" +
            ", offeringsTitle='" + getOfferingsTitle() + "'" +
            ", icon='" + getIcon() + "'" +
            ", metaDescription='" + getMetaDescription() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", published='" + getPublished() + "'" +
            ", updatedAt='" + getUpdatedAt() + "'" +
            "}";
    }
}
