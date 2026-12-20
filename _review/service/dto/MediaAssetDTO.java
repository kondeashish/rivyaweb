package com.rivya.web.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.rivya.web.domain.MediaAsset} entity.
 */
@Schema(description = "Uploaded images that can be used by settings such as the hero image or share image.")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class MediaAssetDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 160)
    private String title;

    @Lob
    private byte[] file;

    private String fileContentType;

    @Size(max = 255)
    private String altText;

    private Instant createdAt;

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

    public byte[] getFile() {
        return file;
    }

    public void setFile(byte[] file) {
        this.file = file;
    }

    public String getFileContentType() {
        return fileContentType;
    }

    public void setFileContentType(String fileContentType) {
        this.fileContentType = fileContentType;
    }

    public String getAltText() {
        return altText;
    }

    public void setAltText(String altText) {
        this.altText = altText;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MediaAssetDTO)) {
            return false;
        }

        MediaAssetDTO mediaAssetDTO = (MediaAssetDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, mediaAssetDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "MediaAssetDTO{" +
            "id=" + getId() +
            ", title='" + getTitle() + "'" +
            ", file='" + getFile() + "'" +
            ", altText='" + getAltText() + "'" +
            ", createdAt='" + getCreatedAt() + "'" +
            "}";
    }
}
