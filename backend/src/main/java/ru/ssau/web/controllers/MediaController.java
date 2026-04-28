package ru.ssau.web.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.ssau.web.dto.MediaDto;
import ru.ssau.web.Interfaces.MediaServiceInterface;
import ru.ssau.web.repository.UserRepository;

import java.util.List;

@RestController
@RequestMapping("/api/media")
@CrossOrigin(origins = "http://localhost:4200")
public class MediaController {

    private final MediaServiceInterface mediaService;
    private final UserRepository userRepository;

    public MediaController(MediaServiceInterface mediaService, UserRepository userRepository) {
        this.mediaService = mediaService;
        this.userRepository = userRepository;
    }

    @GetMapping("/entry/{entryId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<MediaDto>> getMediaByEntry(@PathVariable Long entryId) {
        return ResponseEntity.ok(mediaService.getMediaByEntryId(entryId));
    }

    @PostMapping("/upload/{entryId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MediaDto> uploadMedia(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long entryId,
            @RequestParam("file") MultipartFile file) {

        Long currentUserId = getCurrentUserId(userDetails);
        MediaDto saved = mediaService.uploadMedia(entryId, file, currentUserId);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteMedia(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {

        Long currentUserId = getCurrentUserId(userDetails);
        mediaService.deleteMedia(id, currentUserId);
        return ResponseEntity.noContent().build();
    }

    private Long getCurrentUserId(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .map(u -> u.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}