package com.churchdevinearch.repository;

import com.churchdevinearch.entity.PhotoItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PhotoItemRepository extends JpaRepository<PhotoItem, Long> {
    List<PhotoItem> findByTenantIdOrderByCreatedAtDesc(Long tenantId);

    Optional<PhotoItem> findByIdAndTenantId(Long id, Long tenantId);
}
