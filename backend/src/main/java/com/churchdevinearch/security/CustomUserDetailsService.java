package com.churchdevinearch.security;

import com.churchdevinearch.entity.Role;
import com.churchdevinearch.entity.User;
import com.churchdevinearch.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String credential) throws UsernameNotFoundException {
        String[] parts = credential.split("\\|", 2);
        String workspace = parts.length > 1 ? parts[0].trim() : "";
        String identifier = parts.length > 1 ? parts[1].trim() : credential.trim();

        User user;
        if (workspace.isBlank()) {
            user = userRepository.findByRole(Role.ROLE_SUPER_ADMIN)
                    .filter(candidate -> candidate.getUsername().equalsIgnoreCase(identifier)
                            || candidate.getEmail().equalsIgnoreCase(identifier))
                    .orElseThrow(() -> new UsernameNotFoundException("User not found for identifier: " + identifier));
        } else {
            user = userRepository.findByWorkspaceAndIdentifier(workspace, identifier)
                    .orElseThrow(() -> new UsernameNotFoundException(
                            "User not found for workspace '" + workspace + "' and identifier '" + identifier + "'"));
        }

        return UserPrincipal.create(user);
    }

    @Transactional(readOnly = true)
    public UserDetails loadUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(
                () -> new UsernameNotFoundException("User not found with id : " + id));

        return UserPrincipal.create(user);
    }
}
