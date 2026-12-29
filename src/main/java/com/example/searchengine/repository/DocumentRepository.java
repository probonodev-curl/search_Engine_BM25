package com.example.searchengine.repository;

import com.example.searchengine.model.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Data Access Layer for DocumentEntity.
 *
 * By extending JpaRepository, Spring automatically generates implementations
 * for save(), findById(), findAll(), deleteById(), count(), etc. at runtime.
 */
public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {
}
