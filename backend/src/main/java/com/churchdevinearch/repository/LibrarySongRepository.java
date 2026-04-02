package com.churchdevinearch.repository;

import com.churchdevinearch.entity.LibrarySong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LibrarySongRepository extends JpaRepository<LibrarySong, Long> {
    List<LibrarySong> findByTenantIdOrderBySourceAscNumberAsc(Long tenantId);

    List<LibrarySong> findByTenantIdAndSourceIgnoreCaseOrderByNumberAsc(Long tenantId, String source);

    Optional<LibrarySong> findByIdAndTenantId(Long id, Long tenantId);
}
