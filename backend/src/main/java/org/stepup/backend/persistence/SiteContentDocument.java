package org.stepup.backend.persistence;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "site_content")
public class SiteContentDocument {

    @Id
    private Short id;

    @Column(name = "content_json", nullable = false, columnDefinition = "TEXT")
    private String contentJson;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "updated_by", nullable = false, length = 100)
    private String updatedBy;

    protected SiteContentDocument() {
    }

    public SiteContentDocument(short id, String contentJson, String updatedBy) {
        this.id = id;
        this.contentJson = contentJson;
        this.updatedBy = updatedBy;
        this.updatedAt = Instant.now();
    }

    public String getContentJson() {
        return contentJson;
    }

    public void update(String contentJson, String updatedBy) {
        this.contentJson = contentJson;
        this.updatedBy = updatedBy;
        this.updatedAt = Instant.now();
    }
}
