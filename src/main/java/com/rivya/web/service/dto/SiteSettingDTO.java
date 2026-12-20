package com.rivya.web.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.rivya.web.domain.SiteSetting} entity.
 */
@Schema(description = "Key/value website settings: company details, contact info, home page text, SEO, social links.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SiteSettingDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 80)
    @Pattern(regexp = "^[a-z0-9_]+$")
    private String settingKey;

    @Lob
    private String settingValue;

    @Size(max = 40)
    private String groupName;

    @Size(max = 120)
    private String label;

    private Integer sortOrder;

    private Instant updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSettingKey() {
        return settingKey;
    }

    public void setSettingKey(String settingKey) {
        this.settingKey = settingKey;
    }

    public String getSettingValue() {
        return settingValue;
    }

    public void setSettingValue(String settingValue) {
        this.settingValue = settingValue;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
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
        if (!(o instanceof SiteSettingDTO)) {
            return false;
        }

        SiteSettingDTO siteSettingDTO = (SiteSettingDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, siteSettingDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SiteSettingDTO{" +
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
