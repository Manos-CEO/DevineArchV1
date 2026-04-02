package com.churchdevinearch.repository;

import com.churchdevinearch.entity.User;
import com.churchdevinearch.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    List<User> findByTenantId(Long tenantId);

    boolean existsByTenantIdAndEmailIgnoreCase(Long tenantId, String email);

    boolean existsByTenantIdAndUsernameIgnoreCase(Long tenantId, String username);

    @Query("""
            select user
            from User user
            join user.tenant tenant
            where tenant.subdomain = :workspace
              and (lower(user.username) = lower(:identifier) or lower(user.email) = lower(:identifier))
            """)
    Optional<User> findByWorkspaceAndIdentifier(@Param("workspace") String workspace,
            @Param("identifier") String identifier);

    Optional<User> findByRole(Role role);
}
