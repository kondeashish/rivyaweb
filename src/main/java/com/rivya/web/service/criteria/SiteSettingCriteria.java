package com.rivya.web.service.criteria;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.rivya.web.domain.SiteSetting} entity. This class is used
 * in {@link com.rivya.web.web.rest.SiteSettingResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /site-settings?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SiteSettingCriteria implements Serializable, Criteria {

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter settingKey;

    private StringFilter groupName;

    private StringFilter label;

    private IntegerFilter sortOrder;

    private InstantFilter updatedAt;

    private Boolean distinct;

    public SiteSettingCriteria() {}

    public SiteSettingCriteria(SiteSettingCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.settingKey = other.optionalSettingKey().map(StringFilter::copy).orElse(null);
        this.groupName = other.optionalGroupName().map(StringFilter::copy).orElse(null);
        this.label = other.optionalLabel().map(StringFilter::copy).orElse(null);
        this.sortOrder = other.optionalSortOrder().map(IntegerFilter::copy).orElse(null);
        this.updatedAt = other.optionalUpdatedAt().map(InstantFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public SiteSettingCriteria copy() {
        return new SiteSettingCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getSettingKey() {
        return settingKey;
    }

    public Optional<StringFilter> optionalSettingKey() {
        return Optional.ofNullable(settingKey);
    }

    public StringFilter settingKey() {
        if (settingKey == null) {
            setSettingKey(new StringFilter());
        }
        return settingKey;
    }

    public void setSettingKey(StringFilter settingKey) {
        this.settingKey = settingKey;
    }

    public StringFilter getGroupName() {
        return groupName;
    }

    public Optional<StringFilter> optionalGroupName() {
        return Optional.ofNullable(groupName);
    }

    public StringFilter groupName() {
        if (groupName == null) {
            setGroupName(new StringFilter());
        }
        return groupName;
    }

    public void setGroupName(StringFilter groupName) {
        this.groupName = groupName;
    }

    public StringFilter getLabel() {
        return label;
    }

    public Optional<StringFilter> optionalLabel() {
        return Optional.ofNullable(label);
    }

    public StringFilter label() {
        if (label == null) {
            setLabel(new StringFilter());
        }
        return label;
    }

    public void setLabel(StringFilter label) {
        this.label = label;
    }

    public IntegerFilter getSortOrder() {
        return sortOrder;
    }

    public Optional<IntegerFilter> optionalSortOrder() {
        return Optional.ofNullable(sortOrder);
    }

    public IntegerFilter sortOrder() {
        if (sortOrder == null) {
            setSortOrder(new IntegerFilter());
        }
        return sortOrder;
    }

    public void setSortOrder(IntegerFilter sortOrder) {
        this.sortOrder = sortOrder;
    }

    public InstantFilter getUpdatedAt() {
        return updatedAt;
    }

    public Optional<InstantFilter> optionalUpdatedAt() {
        return Optional.ofNullable(updatedAt);
    }

    public InstantFilter updatedAt() {
        if (updatedAt == null) {
            setUpdatedAt(new InstantFilter());
        }
        return updatedAt;
    }

    public void setUpdatedAt(InstantFilter updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final SiteSettingCriteria that = (SiteSettingCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(settingKey, that.settingKey) &&
            Objects.equals(groupName, that.groupName) &&
            Objects.equals(label, that.label) &&
            Objects.equals(sortOrder, that.sortOrder) &&
            Objects.equals(updatedAt, that.updatedAt) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, settingKey, groupName, label, sortOrder, updatedAt, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SiteSettingCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalSettingKey().map(f -> "settingKey=" + f + ", ").orElse("") +
            optionalGroupName().map(f -> "groupName=" + f + ", ").orElse("") +
            optionalLabel().map(f -> "label=" + f + ", ").orElse("") +
            optionalSortOrder().map(f -> "sortOrder=" + f + ", ").orElse("") +
            optionalUpdatedAt().map(f -> "updatedAt=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
