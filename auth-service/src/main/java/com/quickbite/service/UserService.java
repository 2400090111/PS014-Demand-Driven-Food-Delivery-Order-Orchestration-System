package com.quickbite.service;

import com.quickbite.dto.*;
import com.quickbite.entity.Role;
import com.quickbite.entity.User;
import com.quickbite.repository.UserRepository;
import com.quickbite.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public UserService(UserRepository repo, PasswordEncoder encoder, JwtService jwt) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public void register(RegisterRequest request) {
        if (request.email() == null || request.password() == null || request.name() == null) {
            throw new IllegalArgumentException("name, email and password are required");
        }
        if (repo.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already registered");
        }
        Role role = request.role() == null ? Role.CUSTOMER : request.role();
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(encoder.encode(request.password()));
        user.setPhone(request.phone());
        user.setRole(role);
        user.setActive(true);
        repo.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        User user = repo.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!user.isActive() || !encoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return new LoginResponse(jwt.generate(user), user.getId(), user.getEmail(), user.getRole().name());
    }
}
