package ru.ssau.web.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.ssau.web.dto.MoodHistoryDto;
import ru.ssau.web.Interfaces.MoodHistoryServiceInterface;
import ru.ssau.web.repository.UserRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mood-history")
@CrossOrigin(origins = "http://localhost:4200")
public class MoodHistoryController {

    private final MoodHistoryServiceInterface moodHistoryService;
    private final UserRepository userRepository;

    public MoodHistoryController(MoodHistoryServiceInterface moodHistoryService,
                                 UserRepository userRepository) {
        this.moodHistoryService = moodHistoryService;
        this.userRepository = userRepository;
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MoodHistoryDto>> getHistoryByUser(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long userId) {

        Long currentUserId = getCurrentUserId(userDetails);
        // Проверка: пользователь смотрит только свою историю
        if (!userId.equals(currentUserId)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(moodHistoryService.getHistoryByUserId(userId));
    }

    @PostMapping("/track")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MoodHistoryDto> trackMood(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> request) {

        Long currentUserId = getCurrentUserId(userDetails);
        Long userId = Long.valueOf(request.get("userId").toString());
        Long moodId = Long.valueOf(request.get("moodId").toString());
        String note = request.get("note") != null ? request.get("note").toString() : null;

        MoodHistoryDto saved = moodHistoryService.trackMood(userId, moodId, note, currentUserId);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteHistory(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        Long currentUserId = getCurrentUserId(userDetails);
        moodHistoryService.deleteHistory(id, currentUserId);
        return ResponseEntity.noContent().build();
    }

    private Long getCurrentUserId(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .map(u -> u.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}