package com.churchdevinearch.controller;

import com.churchdevinearch.dto.JwtAuthenticationResponse;
import com.churchdevinearch.dto.LoginRequest;
import com.churchdevinearch.dto.RegisterRequest;
import com.churchdevinearch.dto.CommonDtos;
import com.churchdevinearch.entity.Branch;
import com.churchdevinearch.entity.Church;
import com.churchdevinearch.entity.Diocese;
import com.churchdevinearch.entity.Role;
import com.churchdevinearch.entity.Tenant;
import com.churchdevinearch.entity.User;
import com.churchdevinearch.repository.BranchRepository;
import com.churchdevinearch.repository.ChurchRepository;
import com.churchdevinearch.repository.DioceseRepository;
import com.churchdevinearch.repository.TenantRepository;
import com.churchdevinearch.repository.UserRepository;
import com.churchdevinearch.security.JwtTokenProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final DioceseRepository dioceseRepository;
    private final ChurchRepository churchRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthController(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            TenantRepository tenantRepository,
            DioceseRepository dioceseRepository,
            ChurchRepository churchRepository,
            BranchRepository branchRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.dioceseRepository = dioceseRepository;
        this.churchRepository = churchRepository;
        this.branchRepository = branchRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/login")
    public ResponseEntity<JwtAuthenticationResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        String.format("%s|%s",
                                loginRequest.getWorkspace() == null ? "" : loginRequest.getWorkspace().trim(),
                                loginRequest.getIdentifier().trim()),
                        loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.generateToken(authentication);
        return ResponseEntity.ok(new JwtAuthenticationResponse(jwt));
    }

    @PostMapping("/register")
    public ResponseEntity<CommonDtos.MessageResponse> registerUser(@Valid @RequestBody RegisterRequest signUpRequest) {
        Optional<Tenant> tenantOpt = tenantRepository.findBySubdomain(signUpRequest.getSubdomain());
        Tenant tenant;
        if (tenantOpt.isEmpty()) {
            Tenant createdTenant = new Tenant();
            createdTenant.setName(signUpRequest.getTenantName());
            createdTenant.setSubdomain(signUpRequest.getSubdomain());
            tenant = tenantRepository.save(createdTenant);
        } else {
            tenant = tenantOpt.get();
        }

        Tenant resolvedTenant = tenant;

        if (userRepository.existsByTenantIdAndEmailIgnoreCase(tenant.getId(), signUpRequest.getEmail())) {
            return new ResponseEntity<>(new CommonDtos.MessageResponse("Email address already in use."), HttpStatus.BAD_REQUEST);
        }

        if (userRepository.existsByTenantIdAndUsernameIgnoreCase(tenant.getId(), signUpRequest.getUsername())) {
            return new ResponseEntity<>(new CommonDtos.MessageResponse("Username already in use for this workspace."), HttpStatus.BAD_REQUEST);
        }

        Diocese diocese = dioceseRepository.findByTenantIdAndCode(resolvedTenant.getId(), "main-diocese")
                .orElseGet(() -> {
                    Diocese created = new Diocese();
                    created.setTenant(resolvedTenant);
                    created.setName(signUpRequest.getDioceseName());
                    created.setCode("main-diocese");
                    return dioceseRepository.save(created);
                });

        Church church = churchRepository.findByTenantIdAndCode(resolvedTenant.getId(), "main-church")
                .orElseGet(() -> {
                    Church created = new Church();
                    created.setTenant(resolvedTenant);
                    created.setDiocese(diocese);
                    created.setName(signUpRequest.getChurchName());
                    created.setCode("main-church");
                    created.setMotherChurch(true);
                    return churchRepository.save(created);
                });

        Branch branch = branchRepository.findByTenantIdAndCode(resolvedTenant.getId(), "main-branch")
                .orElseGet(() -> {
                    Branch created = new Branch();
                    created.setTenant(resolvedTenant);
                    created.setChurch(church);
                    created.setName(signUpRequest.getBranchName());
                    created.setCode("main-branch");
                    return branchRepository.save(created);
                });

        User user = new User();
        user.setTenant(tenant);
        user.setDiocese(diocese);
        user.setChurch(church);
        user.setBranch(branch);
        user.setUsername(signUpRequest.getUsername());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));
        user.setRole(Role.ROLE_CHURCH_ADMIN);

        userRepository.save(user);

        return ResponseEntity.ok(new CommonDtos.MessageResponse("User registered successfully."));
    }
}
