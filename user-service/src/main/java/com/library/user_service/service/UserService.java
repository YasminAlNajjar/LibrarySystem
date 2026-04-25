package com.library.user_service.service;

import com.library.user_service.dto.UserRequest;
import com.library.user_service.dto.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserRequest request);
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long id);
    void deleteUser(Long id);
}
