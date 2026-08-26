package com.arpan.smartevent.service;

import com.arpan.smartevent.dto.AuthResponseDto;
import com.arpan.smartevent.dto.LoginRequestDto;
import com.arpan.smartevent.dto.RegisterRequestDto;
import com.arpan.smartevent.entity.User;
import com.arpan.smartevent.exception.ResourceNotFoundException;
import com.arpan.smartevent.repository.UserRepository;
import com.arpan.smartevent.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponseDto register(RegisterRequestDto request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        User savedUser = userRepository.save(user);

        String token = jwtUtil.generateToken(savedUser.getEmail());

        return new AuthResponseDto(token, savedUser.getName(), savedUser.getEmail(), savedUser.getRole().name());
    }

    public AuthResponseDto login(LoginRequestDto request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResourceNotFoundException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getEmail());

        return new AuthResponseDto(token, user.getName(), user.getEmail(), user.getRole().name());
    }
}