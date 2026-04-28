package ru.ssau.web.Interfaces;

import ru.ssau.web.dto.userdto.UserRequestDto;
import ru.ssau.web.dto.userdto.UserResponseDto;
import java.util.List;

public interface UserServiceInterface {
    UserResponseDto getUserById(Long id);
    UserResponseDto updateUser(Long id, UserRequestDto request, Long currentUserId);
    void deleteUser(Long id, Long currentUserId);

    // ADMIN ONLY
    List<UserResponseDto> getAllUsers();
    void banUser(Long userId, Long adminId);
    void unbanUser(Long userId, Long adminId);
}