package com.churchdevinearch.service.support;

import com.churchdevinearch.exception.ForbiddenOperationException;
import com.churchdevinearch.exception.ResourceNotFoundException;
import com.churchdevinearch.repository.UserRepository;
import com.churchdevinearch.security.TenantContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentRequestService {

    private final UserRepository userRepository;

    public CurrentRequestService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Long currentTenantId() {
        Long tenantId = TenantContext.getCurrentTenant();
        if (tenantId == null) {
            throw new ForbiddenOperationException("No tenant scope available for the current request.");
        }
        return tenantId;
    }

    public Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new ForbiddenOperationException("No authenticated user context available.");
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails userDetails
                && userDetails instanceof com.churchdevinearch.security.UserPrincipal userPrincipal) {
            return userPrincipal.getId();
        }

        throw new ForbiddenOperationException("Unsupported authentication principal.");
    }

    public com.churchdevinearch.entity.User currentUser() {
        return userRepository.findById(currentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Current user could not be resolved."));
    }
}
