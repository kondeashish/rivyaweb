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
 * Key/value website settings: company details, contact info, home page text, SEO, social links.
 */
@Entity
@Table(name = "site_setting")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SiteSetting implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 80)
    @Pattern(regexp = "^[a-z0-9_]+$")
    @Column(name = "setting_key", length = 80, nullable = false, unique = true)
    private String settingKey;

    @JdbcTypeCode(SqlTypes.LONG32VARCHAR)
    @Column(name = "setting_value")
    private String settingValue;

    @Size(max = 40)
    @Column(name = "group_name", length = 40)
    private String groupName;

    @Size(max = 120)
    @Column(name = "label", length = 120)
    private String label;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SiteSetting id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSettingKey() {
        return this.settingKey;
    }

    public SiteSetting settingKey(String settingKey) {
        this.setSettingKey(settingKey);
        return this;
    }

    public void setSettingKey(String settingKey) {
        this.settingKey = settingKey;
    }

    public String getSettingValue() {
        return this.settingValue;
    }

    public SiteSetting settingValue(String settingValue) {
        this.setSettingValue(settingValue);
        return this;
    }

    public void setSettingValue(String settingValue) {
        this.settingValue = settingValue;
    }

    public String getGroupName() {
        return this.groupName;
    }

    public SiteSetting groupName(String groupName) {
        this.setGroupName(groupName);
        return this;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getLabel() {
        return this.label;
    }

    public SiteSetting label(String label) {
        this.setLabel(label);
        return this;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public SiteSetting sortOrder(Integer sortOrder) {
        this.setSortOrder(sortOrder);
        return this;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Instant getUpdatedAt() {
        return this.updatedAt;
    }

    public SiteSetting updatedAt(Instant updatedAt) {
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
        if (!(o instanceof SiteSetting)) {
            return false;
        }
        return getId() != null && getId().equals(((SiteSetting) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SiteSetting{" +
            "id=" + getId() +
            ", settingKey='" + getSettingKey() + "'" +
            ", settingValue='" + getSettingValue() + "'" +
            ", groupName='" + getGroupName() + "'" +
            ", label='" + getLabel() + "'" +
            ", sortOrder=" + getSortOrder() +
            ", updatedAt='" + getUpdatedAt() + "'" +
            "}";
    }
}
