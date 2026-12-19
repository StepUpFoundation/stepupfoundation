package org.stepup.backend.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteContentRepository extends JpaRepository<SiteContentDocument, Short> {
}
