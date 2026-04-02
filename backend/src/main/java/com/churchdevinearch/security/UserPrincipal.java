package com.churchdevinearch.security;

import com.churchdevinearch.entity.Branch;
import com.churchdevinearch.entity.Church;
import com.churchdevinearch.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

@Getter
public class UserPrincipal implements UserDetails {
    private final Long id;
    private final Long tenantId;
    private final String tenantSubdomain;
    private final String email;
    private final String username;
    private final String password;
    private final Long churchId;
    private final Long branchId;
    private final Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(Long id, Long tenantId, String tenantSubdomain, String email, String username, String password,
            Long churchId, Long branchId,
            Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.tenantId = tenantId;
        this.tenantSubdomain = tenantSubdomain;
        this.email = email;
        this.username = username;
        this.password = password;
        this.churchId = churchId;
        this.branchId = branchId;
        this.authorities = authorities;
    }

    public static UserPrincipal create(User user) {
        GrantedAuthority authority = new SimpleGrantedAuthority(user.getRole().name());
        Church church = user.getChurch();
        Branch branch = user.getBranch();

        return new UserPrincipal(
                user.getId(),
                user.getTenant().getId(),
                user.getTenant().getSubdomain(),
                user.getEmail(),
                user.getUsername(),
                user.getPassword(),
                church != null ? church.getId() : null,
                branch != null ? branch.getId() : null,
                Collections.singletonList(authority));
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
