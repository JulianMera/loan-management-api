package com.makertest.mytest.services;

import com.makertest.mytest.dto.UserRequestDTO;
import com.makertest.mytest.dto.UserResponseDTO;
import com.makertest.mytest.dto.UserUpdateDTO;

import java.util.List;

public interface UserService {
    UserResponseDTO createUser(UserRequestDTO request);
    UserResponseDTO getUserById(Long id);
    List<UserResponseDTO> getAllUsers();
    UserResponseDTO updateUser(Long id, UserUpdateDTO request);
    void deleteUser(Long id);
}
