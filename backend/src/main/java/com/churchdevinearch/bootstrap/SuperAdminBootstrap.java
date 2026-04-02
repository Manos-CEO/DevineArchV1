package com.churchdevinearch.bootstrap;

import com.churchdevinearch.config.SuperAdminProperties;
import com.churchdevinearch.entity.Branch;
import com.churchdevinearch.entity.Church;
import com.churchdevinearch.entity.Diocese;
import com.churchdevinearch.entity.AuditLog;
import com.churchdevinearch.entity.Role;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.entity.User;
import com.churchdevinearch.repository.AuditLogRepository;
import com.churchdevinearch.repository.BranchRepository;
import com.churchdevinearch.repository.ChurchRepository;
import com.churchdevinearch.repository.DioceseRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.repository.UserRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Configuration
public class SuperAdminBootstrap {

    @Bean
    ApplicationRunner seedSuperAdmin(
            SuperAdminProperties properties,
            TenantRepository tenantRepository,
            DioceseRepository dioceseRepository,
            ChurchRepository churchRepository,
            BranchRepository branchRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuditLogRepository auditLogRepository) {
        return args -> {
            if (!properties.enabled()
                    || !StringUtils.hasText(properties.workspace())
                    || !StringUtils.hasText(properties.username())
                    || !StringUtils.hasText(properties.email())
                    || !StringUtils.hasText(properties.password())) {
                return;
            }

            Tenant tenant = tenantRepository.findBySubdomain(properties.workspace())
                    .orElseGet(() -> {
                        Tenant created = new Tenant();
                        created.setName(StringUtils.hasText(properties.tenantName()) ? properties.tenantName() : "System Tenant");
                        created.setSubdomain(properties.workspace());
                        return tenantRepository.save(created);
                    });

            Diocese diocese = dioceseRepository.findByTenantIdAndCode(tenant.getId(), "system-diocese")
                    .orElseGet(() -> {
                        Diocese created = new Diocese();
                        created.setTenant(tenant);
                        created.setName(StringUtils.hasText(properties.dioceseName()) ? properties.dioceseName() : "System Diocese");
                        created.setCode("system-diocese");
                        return dioceseRepository.save(created);
                    });

            Church church = churchRepository.findByTenantIdAndCode(tenant.getId(), "system-church")
                    .orElseGet(() -> {
                        Church created = new Church();
                        created.setTenant(tenant);
                        created.setDiocese(diocese);
                        created.setName(StringUtils.hasText(properties.churchName()) ? properties.churchName() : "System Church");
                        created.setCode("system-church");
                        created.setMotherChurch(true);
                        return churchRepository.save(created);
                    });

            Branch branch = branchRepository.findByTenantIdAndCode(tenant.getId(), "system-branch")
                    .orElseGet(() -> {
                        Branch created = new Branch();
                        created.setTenant(tenant);
                        created.setChurch(church);
                        created.setName(StringUtils.hasText(properties.branchName()) ? properties.branchName() : "System Branch");
                        created.setCode("system-branch");
                        return branchRepository.save(created);
                    });

            User user = userRepository.findByRole(Role.ROLE_SUPER_ADMIN).orElseGet(User::new);
            boolean isNewUser = user.getId() == null;
            boolean requiresUpdate = isNewUser
                    || !Objects.equals(user.getTenant(), tenant)
                    || !Objects.equals(user.getDiocese(), diocese)
                    || !Objects.equals(user.getChurch(), church)
                    || !Objects.equals(user.getBranch(), branch)
                    || !properties.username().equals(user.getUsername())
                    || !properties.email().equalsIgnoreCase(user.getEmail());

            user.setTenant(tenant);
            user.setDiocese(diocese);
            user.setChurch(church);
            user.setBranch(branch);
            user.setUsername(properties.username());
            user.setEmail(properties.email());
            user.setPassword(passwordEncoder.encode(properties.password()));
            user.setRole(Role.ROLE_SUPER_ADMIN);
            User savedUser = userRepository.save(user);

            if (requiresUpdate) {
                AuditLog auditLog = new AuditLog();
                auditLog.setTenant(tenant);
                auditLog.setActorUser(savedUser);
                auditLog.setAction(isNewUser ? "CREATE" : "UPDATE");
                auditLog.setEntityType("User");
                auditLog.setEntityId(savedUser.getId());
                auditLog.setSummary(isNewUser
                        ? "Created environment-seeded super admin user."
                        : "Updated environment-seeded super admin user.");
                auditLog.setMetadataJson("{\"seedSource\":\"environment\",\"role\":\"ROLE_SUPER_ADMIN\"}");
                auditLogRepository.save(auditLog);
            }
        };
    }
}
