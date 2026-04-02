package com.churchdevinearch.repository;

import com.churchdevinearch.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByTenantId(Long tenantId);

    List<Member> findByTenantIdAndNameContainingIgnoreCase(Long tenantId, String name);

    Optional<Member> findByIdAndTenantId(Long id, Long tenantId);
}
