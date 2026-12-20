package com.rivya.web.service.dto;

import com.rivya.web.domain.enumeration.HighlightGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.rivya.web.domain.Highlight} entity.
 */
@Schema(description = "Short items: key strengths (home), core values and reasons to choose Rivya (about).")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class HighlightDTO implements Serializable {

    private Long id;

    @NotNull
    private HighlightGroup groupName;

    @NotNull
    @Size(max = 150)
    private String title;

    @Size(max = 500)
    private String body;

    @Size(max = 40)
    private String icon;

    private Integer sortOrder;

    @NotNull
    private Boolean published;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public HighlightGroup getGroupName() {
        return groupName;
    }

    public void setGroupName(HighlightGroup groupName) {
        this.groupName = groupName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof HighlightDTO)) {
            return false;
        }

        HighlightDTO highlightDTO = (HighlightDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, highlightDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "HighlightDTO{" +
            "id=" + getId() +
            ", groupName='" + getGroupName() + "'" +
            ", title='" + getTitle() + "'" +
            ", body='" + getBody() + "'" +
            ", icon='" + getIcon() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", published='" + getPublished() + "'" +
            "}";
    }
}
