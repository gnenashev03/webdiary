package ru.ssau.web.Interfaces;

import ru.ssau.web.dto.userdto.UserRequestDto;
import ru.ssau.web.dto.userdto.UserResponseDto;
import java.util.Map;

public interface AuthServiceInterface {
    Map<String, Object> register(UserRequestDto request);
    Map<String, Object> login(String username, String password);
    Map<String, String> refreshToken(String refreshToken);
    UserResponseDto getCurrentUser(String username);
}