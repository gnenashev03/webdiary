package ru.ssau.web.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.ssau.web.dto.MoodDto;
import ru.ssau.web.Interfaces.MoodServiceInterface;

import java.util.List;

@RestController
@RequestMapping("/api/moods")
@CrossOrigin(origins = "http://localhost:4200")
public class MoodController {

    private final MoodServiceInterface moodService;

    public MoodController(MoodServiceInterface moodService) {
        this.moodService = moodService;
    }

    @GetMapping
    @PreAuthorize("permitAll()") // Настроения видны всем
    public ResponseEntity<List<MoodDto>> getAllMoods() {
        return ResponseEntity.ok(moodService.getAllMoods());
    }

    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public ResponseEntity<MoodDto> getMood(@PathVariable Long id) {
        return ResponseEntity.ok(moodService.getMoodById(id));
    }

    // ===== ADMIN ONLY =====

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MoodDto> createMood(@RequestBody MoodDto dto) {
        return ResponseEntity.ok(moodService.createMood(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MoodDto> updateMood(@PathVariable Long id, @RequestBody MoodDto dto) {
        return ResponseEntity.ok(moodService.updateMood(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMood(@PathVariable Long id) {
        moodService.deleteMood(id);
        return ResponseEntity.noContent().build();
    }
}