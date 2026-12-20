package com.rivya.web.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * A proprietary software product. Features and benefits are one per line.
 */
@Entity
@Table(name = "product")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 160)
    @Column(name = "name", length = 160, nullable = false)
    private String name;

    @NotNull
    @Size(max = 120)
    @Pattern(regexp = "^[a-z0-9-]+$")
    @Column(name = "slug", length = 120, nullable = false, unique = true)
    private String slug;

    @Size(max = 200)
    @Column(name = "tagline", length = 200)
    private String tagline;

    @Size(max = 100)
    @Column(name = "category", length = 100)
    private String category;

    @NotNull
    @Size(max = 400)
    @Column(name = "summary", length = 400, nullable = false)
    private String summary;

    @JdbcTypeCode(SqlTypes.LONG32VARCHAR)
    @Column(name = "body")
    private String body;

    @JdbcTypeCode(SqlTypes.LONG32VARCHAR)
    @Column(name = "features")
    private String features;

    @JdbcTypeCode(SqlTypes.LONG32VARCHAR)
    @Column(name = "benefits")
    private String benefits;

    @Size(max = 40)
    @Column(name = "icon", length = 40)
    private String icon;

    @Size(max = 300)
    @Column(name = "meta_description", length = 300)
    private String metaDescription;

    @NotNull
    @Column(name = "featured", nullable = false)
    private Boolean featured;

    @NotNull
    @Column(name = "published", nullable = false)
    private Boolean published;

    @NotNull
    @Column(name = "sample_content", nullable = false)
    private Boolean sampleContent;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Product id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Product name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return this.slug;
    }

    public Product slug(String slug) {
        this.setSlug(slug);
        return this;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getTagline() {
        return this.tagline;
    }

    public Product tagline(String tagline) {
        this.setTagline(tagline);
        return this;
    }

    public void setTagline(String tagline) {
        this.tagline = tagline;
    }

    public String getCategory() {
        return this.category;
    }

    public Product category(String category) {
        this.setCategory(category);
        return this;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSummary() {
        return this.summary;
    }

    public Product summary(String summary) {
        this.setSummary(summary);
        return this;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getBody() {
        return this.body;
    }

    public Product body(String body) {
        this.setBody(body);
        return this;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getFeatures() {
        return this.features;
    }

    public Product features(String features) {
        this.setFeatures(features);
        return this;
    }

    public void setFeatures(String features) {
        this.features = features;
    }

    public String getBenefits() {
        return this.benefits;
    }

    public Product benefits(String benefits) {
        this.setBenefits(benefits);
        return this;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    public String getIcon() {
        return this.icon;
    }

    public Product icon(String icon) {
        this.setIcon(icon);
        return this;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getMetaDescription() {
        return this.metaDescription;
    }

    public Product metaDescription(String metaDescription) {
        this.setMetaDescription(metaDescription);
        return this;
    }

    public void setMetaDescription(String metaDescription) {
        this.metaDescription = metaDescription;
    }

    public Boolean getFeatured() {
        return this.featured;
    }

    public Product featured(Boolean featured) {
        this.setFeatured(featured);
        return this;
    }

    public void setFeatured(Boolean featured) {
        this.featured = featured;
    }

    public Boolean getPublished() {
        return this.published;
    }

    public Product published(Boolean published) {
        this.setPublished(published);
        return this;
    }

    public void setPublished(Boolean published) {
        this.published = published;
    }

    public Boolean getSampleContent() {
        return this.sampleContent;
    }

    public Product sampleContent(Boolean sampleContent) {
        this.setSampleContent(sampleContent);
        return this;
    }

    public void setSampleContent(Boolean sampleContent) {
        this.sampleContent = sampleContent;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Product sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public Product updatedAt(Instant updatedAt) {
        this.setUpdatedAt(updatedAt);
        return this;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Product)) {
            return false;
        }
        return getId() != null && getId().equals(((Product) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Product{" +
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
