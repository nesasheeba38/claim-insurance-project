package com.insurance.service.impl;

import com.insurance.dto.response.UserResponse;
import com.insurance.entity.User;
import com.insurance.enums.Role;
import com.insurance.exception.ResourceNotFoundException;
import com.insurance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserAdminService {

    private final UserRepository userRepository;

    public Page<UserResponse> getAllUsers(int page, int size, String role, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        if (role != null && !role.isBlank()) {
            Role r = Role.valueOf(role.toUpperCase());
            if (search != null && !search.isBlank()) {
                return userRepository.searchByRoleAndKeyword(r, search, pageable)
                        .map(AuthService::mapToUserResponse);
            }
            return userRepository.findByRole(r, pageable).map(AuthService::mapToUserResponse);
        } else if (search != null && !search.isBlank()) {
            return userRepository.searchAllUsers(search, pageable).map(AuthService::mapToUserResponse);
        }
        return userRepository.findAll(pageable).map(AuthService::mapToUserResponse);
    }

    public UserResponse getUserById(Long id) {
        return AuthService.mapToUserResponse(userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id)));
    }

    @Transactional
    public UserResponse updateUserRole(Long id, Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setRole(role);
        return AuthService.mapToUserResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setEnabled(!user.isEnabled());
        return AuthService.mapToUserResponse(userRepository.save(user));
    }
}
