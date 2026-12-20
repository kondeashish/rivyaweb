package com.rivya.web.domain;

import com.rivya.web.domain.enumeration.HighlightGroup;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Short items: key strengths (home), core values and reasons to choose Rivya (about).
 */
@Entity
@Table(name = "highlight")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Highlight implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "group_name", nullable = false)
    private HighlightGroup groupName;

    @NotNull
    @Size(max = 150)
    @Column(name = "title", length = 150, nullable = false)
    private String title;

    @Size(max = 500)
    @Column(name = "body", length = 500)
    private String body;

    @Size(max = 40)
    @Column(name = "icon", length = 40)
    private String icon;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @NotNull
    @Column(name = "published", nullable = false)
    private Boolean published;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Highlight id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public HighlightGroup getGroupName() {
        return this.groupName;
    }

    public Highlight groupName(HighlightGroup groupName) {
        this.setGroupName(groupName);
        return this;
    }

    public void setGroupName(HighlightGroup groupName) {
        this.groupName = groupName;
    }

    public String getTitle() {
        return this.title;
    }

    public Highlight title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return this.body;
    }

    public Highlight body(String body) {
        this.setBody(body);
        return this;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getIcon() {
        return this.icon;
    }

    public Highlight icon(String icon) {
        this.setIcon(icon);
        return this;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Highlight sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Boolean getPublished() {
        return this.published;
    }

    public Highlight published(Boolean published) {
        this.setPublished(published);
        return this;
    }

    public void setPublished(Boolean published) {
        this.published = published;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Highlight)) {
            return false;
        }
        return getId() != null && getId().equals(((Highlight) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Highlight{" +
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
