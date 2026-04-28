package ru.ssau.web.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.ssau.web.dto.TagDto;
import ru.ssau.web.Interfaces.TagServiceInterface;
import ru.ssau.web.repository.UserRepository;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
@CrossOrigin(origins = "http://localhost:4200")
public class TagController {

    private final TagServiceInterface tagService;
    private final UserRepository userRepository;

    public TagController(TagServiceInterface tagService, UserRepository userRepository) {
        this.tagService = tagService;
        this.userRepository = userRepository;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TagDto>> getMyTags(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long userId) {
        return ResponseEntity.ok(tagService.getTagsByUserId(userId));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TagDto> createTag(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long userId,
            @RequestBody TagDto dto) {
        return ResponseEntity.ok(tagService.createTag(userId, dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TagDto> updateTag(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody TagDto dto) {
        Long currentUserId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(tagService.updateTag(id, dto, currentUserId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteTag(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        Long currentUserId = getCurrentUserId(userDetails);
        tagService.deleteTag(id, currentUserId);
        return ResponseEntity.noContent().build();
    }

    private Long getCurrentUserId(UserDetails userDetails) {
        return userRepository.findByUsername(userDetails.getUsername())
                .map(u -> u.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}