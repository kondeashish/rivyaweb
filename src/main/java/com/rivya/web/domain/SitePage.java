package com.rivya.web.domain;

import com.rivya.web.domain.enumeration.PageKind;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Policy and help pages (Privacy Policy, Terms, Cookie Policy, etc.). Body is Markdown.
 */
@Entity
@Table(name = "site_page")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SitePage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 200)
    @Column(name = "title", length = 200, nullable = false)
    private String title;

    @NotNull
    @Size(max = 120)
    @Pattern(regexp = "^[a-z0-9-]+$")
    @Column(name = "slug", length = 120, nullable = false, unique = true)
    private String slug;

    @Size(max = 300)
    @Column(name = "meta_description", length = 300)
    private String metaDescription;

    @JdbcTypeCode(SqlTypes.LONG32VARCHAR)
    @Column(name = "body")
    private String body;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false)
    private PageKind kind;

    @NotNull
    @Column(name = "published", nullable = false)
    private Boolean published;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SitePage id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return this.title;
    }

    public SitePage title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return this.slug;
    }

    public SitePage slug(String slug) {
        this.setSlug(slug);
        return this;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getMetaDescription() {
        return this.metaDescription;
    }

    public SitePage metaDescription(String metaDescription) {
        this.setMetaDescription(metaDescription);
        return this;
    }

    public void setMetaDescription(String metaDescription) {
        this.metaDescription = metaDescription;
    }

    public String getBody() {
        return this.body;
    }

    public SitePage body(String body) {
        this.setBody(body);
        return this;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public PageKind getKind() {
        return this.kind;
    }

    public SitePage kind(PageKind kind) {
        this.setKind(kind);
        return this;
    }

    public void setKind(PageKind kind) {
        this.kind = kind;
    }

    public Boolean getPublished() {
        return this.published;
    }

    public SitePage published(Boolean published) {
        this.setPublished(published);
        return this;
    }

    public void setPublished(Boolean published) {
        this.published = published;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public SitePage sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public SitePage updatedAt(Instant updatedAt) {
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
        if (!(o instanceof SitePage)) {
            return false;
        }
        return getId() != null && getId().equals(((SitePage) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SitePage{" +
            "id=" + getId() +
            ", title='" + getTitle() + "'" +
            ", slug='" + getSlug() + "'" +
            ", metaDescription='" + getMetaDescription() + "'" +
            ", body='" + getBody() + "'" +
            ", kind='" + getKind() + "'" +
            ", published='" + getPublished() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", updatedAt='" + getUpdatedAt() + "'" +
            "}";
    }
}
