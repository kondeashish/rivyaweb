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
 * A service shown on the Services pages. Body is Markdown; offerings are one per line, shown under offeringsTitle (e.g. \"Key offerings\").
 */
@Entity
@Table(name = "service_offering")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ServiceOffering implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 160)
    @Column(name = "title", length = 160, nullable = false)
    private String title;

    @NotNull
    @Size(max = 120)
    @Pattern(regexp = "^[a-z0-9-]+$")
    @Column(name = "slug", length = 120, nullable = false, unique = true)
    private String slug;

    @NotNull
    @Size(max = 400)
    @Column(name = "summary", length = 400, nullable = false)
    private String summary;

    @JdbcTypeCode(SqlTypes.LONG32VARCHAR)
    @Column(name = "body")
    private String body;

    @JdbcTypeCode(SqlTypes.LONG32VARCHAR)
    @Column(name = "offerings")
    private String offerings;

    @Size(max = 80)
    @Column(name = "offerings_title", length = 80)
    private String offeringsTitle;

    @Size(max = 40)
    @Column(name = "icon", length = 40)
    private String icon;

    @Size(max = 300)
    @Column(name = "meta_description", length = 300)
    private String metaDescription;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @NotNull
    @Column(name = "published", nullable = false)
    private Boolean published;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public ServiceOffering id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return this.title;
    }

    public ServiceOffering title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return this.slug;
    }

    public ServiceOffering slug(String slug) {
        this.setSlug(slug);
        return this;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getSummary() {
        return this.summary;
    }

    public ServiceOffering summary(String summary) {
        this.setSummary(summary);
        return this;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getBody() {
        return this.body;
    }

    public ServiceOffering body(String body) {
        this.setBody(body);
        return this;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getOfferings() {
        return this.offerings;
    }

    public ServiceOffering offerings(String offerings) {
        this.setOfferings(offerings);
        return this;
    }

    public void setOfferings(String offerings) {
        this.offerings = offerings;
    }

    public String getOfferingsTitle() {
        return this.offeringsTitle;
    }

    public ServiceOffering offeringsTitle(String offeringsTitle) {
        this.setOfferingsTitle(offeringsTitle);
        return this;
    }

    public void setOfferingsTitle(String offeringsTitle) {
        this.offeringsTitle = offeringsTitle;
    }

    public String getIcon() {
        return this.icon;
    }

    public ServiceOffering icon(String icon) {
        this.setIcon(icon);
        return this;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getMetaDescription() {
        return this.metaDescription;
    }

    public ServiceOffering metaDescription(String metaDescription) {
        this.setMetaDescription(metaDescription);
        return this;
    }

    public void setMetaDescription(String metaDescription) {
        this.metaDescription = metaDescription;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public ServiceOffering sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Boolean getPublished() {
        return this.published;
    }

    public ServiceOffering published(Boolean published) {
        this.setPublished(published);
        return this;
    }

    public void setPublished(Boolean published) {
        this.published = published;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public ServiceOffering updatedAt(Instant updatedAt) {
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
        if (!(o instanceof ServiceOffering)) {
            return false;
        }
        return getId() != null && getId().equals(((ServiceOffering) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ServiceOffering{" +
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
