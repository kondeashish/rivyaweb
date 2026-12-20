package com.rivya.web.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.rivya.web.domain.Product} entity.
 */
@Schema(description = "A proprietary software product. Features and benefits are one per line.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 160)
    private String name;

    @NotNull
    @Size(max = 120)
    @Pattern(regexp = "^[a-z0-9-]+$")
    private String slug;

    @Size(max = 200)
    private String tagline;

    @Size(max = 100)
    private String category;

    @NotNull
    @Size(max = 400)
    private String summary;

    @Lob
    private String body;

    @Lob
    private String features;

    @Lob
    private String benefits;

    @Size(max = 40)
    private String icon;

    @Size(max = 300)
    private String metaDescription;

    @NotNull
    private Boolean featured;

    @NotNull
    private Boolean published;

    @NotNull
    private Boolean sampleContent;

    private Integer sortOrder;

    private Instant updatedAt;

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

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getTagline() {
        return tagline;
    }

    public void setTagline(String tagline) {
        this.tagline = tagline;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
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

    public String getFeatures() {
        return features;
    }

    public void setFeatures(String features) {
        this.features = features;
    }

    public String getBenefits() {
        return benefits;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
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

    public Boolean getFeatured() {
        return featured;
    }

    public void setFeatured(Boolean featured) {
        this.featured = featured;
    }

    public Boolean getPublished() {
        return published;
    }

    public void setPublished(Boolean published) {
        this.published = published;
    }

    public Boolean getSampleContent() {
        return sampleContent;
    }

    public void setSampleContent(Boolean sampleContent) {
        this.sampleContent = sampleContent;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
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
        if (!(o instanceof ProductDTO)) {
            return false;
        }

        ProductDTO productDTO = (ProductDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, productDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", slug='" + getSlug() + "'" +
            ", tagline='" + getTagline() + "'" +
            ", category='" + getCategory() + "'" +
            ", summary='" + getSummary() + "'" +
            ", body='" + getBody() + "'" +
            ", features='" + getFeatures() + "'" +
            ", benefits='" + getBenefits() + "'" +
            ", icon='" + getIcon() + "'" +
            ", metaDescription='" + getMetaDescription() + "'" +
            ", featured='" + getFeatured() + "'" +
            ", published='" + getPublished() + "'" +
            ", sampleContent='" + getSampleContent() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", updatedAt='" + getUpdatedAt() + "'" +
            "}";
    }
}
