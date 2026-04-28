package ru.ssau.web.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.ssau.web.Interfaces.EntryServiceInterface;
import ru.ssau.web.dto.EntryDto;
import ru.ssau.web.entity.User;
import ru.ssau.web.repository.UserRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/entries")
@CrossOrigin(origins = "http://localhost:4200")
public class EntryController {

    private final EntryServiceInterface entryService;
    private final UserRepository userRepository;

    public EntryController(EntryServiceInterface entryService, UserRepository userRepository) {
        this.entryService = entryService;
        this.userRepository = userRepository;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<EntryDto>> getMyEntries(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long userId) {
        return ResponseEntity.ok(entryService.getEntriesByUserId(userId));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EntryDto> createEntry(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long userId,
            @RequestBody EntryDto dto) {
        return ResponseEntity.ok(entryService.createEntry(userId, dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EntryDto> updateEntry(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody EntryDto dto) {
        Long currentUserId = getCurrentUserId(userDetails);
        return ResponseEntity.ok(entryService.updateEntry(id, dto, currentUserId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getEntry(@PathVariable Long id) {
        String currentUsername = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        try {
            EntryDto entry = entryService.getEntryById(id, currentUsername);
            return ResponseEntity.ok(entry);
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of("error", "Entry not found"));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteEntry(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        Long currentUserId = getCurrentUserId(userDetails);
        entryService.deleteEntry(id, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<EntryDto>> getAllEntriesAdmin() {
        return ResponseEntity.ok(entryService.getAllEntries());
    }

    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteEntryAdmin(@PathVariable Long id) {
        entryService.deleteEntryAdmin(id);
        return ResponseEntity.noContent().build();
    }

    private Long getCurrentUserId(UserDetails userDetails) {
        if (userDetails == null) {
            throw new RuntimeException("User not authenticated");
        }
        return userRepository.findByUsername(userDetails.getUsername())
                .map(User::getId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userDetails.getUsername()));
    }
}
