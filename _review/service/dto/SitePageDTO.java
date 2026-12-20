package com.rivya.web.service.dto;

import com.rivya.web.domain.enumeration.PageKind;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.rivya.web.domain.SitePage} entity.
 */
@Schema(description = "Policy and help pages (Privacy Policy, Terms, Cookie Policy, etc.). Body is Markdown.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SitePageDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    private String title;

    @NotNull
    @Size(max = 120)
    @Pattern(regexp = "^[a-z0-9-]+$")
    private String slug;

    @Size(max = 300)
    private String metaDescription;

    @Lob
    private String body;

    @NotNull
    private PageKind kind;

    @NotNull
    private Boolean published;

    private Integer sortOrder;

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

    public String getMetaDescription() {
        return metaDescription;
    }

    public void setMetaDescription(String metaDescription) {
        this.metaDescription = metaDescription;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public PageKind getKind() {
        return kind;
    }

    public void setKind(PageKind kind) {
        this.kind = kind;
    }

    public Boolean getPublished() {
        return published;
    }

    public void setPublished(Boolean published) {
        this.published = published;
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
        if (!(o instanceof SitePageDTO)) {
            return false;
        }

        SitePageDTO sitePageDTO = (SitePageDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, sitePageDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SitePageDTO{" +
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
