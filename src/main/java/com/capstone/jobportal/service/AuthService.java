package com.capstone.jobportal.service;

import com.capstone.jobportal.domain.*;
import com.capstone.jobportal.dto.*;
import com.capstone.jobportal.exception.ApiException;
import com.capstone.jobportal.repository.*;
import com.capstone.jobportal.security.TokenService;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final CompanyRepository companies;
    private final PasswordEncoder encoder;
    private final TokenService tokens;

    public AuthService(UserRepository users, CompanyRepository companies,
                       PasswordEncoder encoder, TokenService tokens) {
        this.users = users;
        this.companies = companies;
        this.encoder = encoder;
        this.tokens = tokens;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }
        boolean employer = request.role() == Role.EMPLOYER;
        if (employer && (request.companyName() == null || request.companyName().isBlank())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "companyName is required for employers");
        }
        User user = users.save(new User(request.name().trim(), email,
                encoder.encode(request.password()), request.role()));
        if (employer) {
            companies.save(new Company(request.companyName().trim(), user));
        }
        return respond(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmail(request.email().trim().toLowerCase(Locale.ROOT))
                .filter(u -> encoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return respond(user);
    }

    private AuthResponse respond(User user) {
        return new AuthResponse(tokens.issue(user), user.getName(), user.getRole());
    }
}
