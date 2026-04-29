package ru.ssau.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import ru.ssau.web.dto.MoodHistoryDto;
import ru.ssau.web.entity.Mood;
import ru.ssau.web.entity.MoodHistory;
import ru.ssau.web.entity.User;
import ru.ssau.web.repository.MoodHistoryRepository;
import ru.ssau.web.repository.MoodRepository;
import ru.ssau.web.repository.UserRepository;
import ru.ssau.web.service.MoodHistoryServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MoodHistoryServiceImplTest {

    @Mock private MoodHistoryRepository moodHistoryRepository;
    @Mock private MoodRepository moodRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private MoodHistoryServiceImpl moodHistoryService;

    private User user;
    private Mood mood;
    private MoodHistory history;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@test.com");
        user.setPasswordHash("hash");

        mood = new Mood();
        mood.setId(1L);
        mood.setName("Happy");
        mood.setEmoji("😊");

        history = new MoodHistory();
        history.setId(5L);
        history.setUser(user);
        history.setMood(mood);
        history.setNote("Feeling great");
    }

    // ===== trackMood =====

    @Test
    void trackMood_shouldSaveAndReturnDto() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(moodRepository.findById(1L)).thenReturn(Optional.of(mood));
        when(moodHistoryRepository.save(any(MoodHistory.class))).thenReturn(history);

        MoodHistoryDto result = moodHistoryService.trackMood(1L, 1L, "Feeling great", 1L);

        assertNotNull(result);
        assertEquals("Happy", result.getMoodName());
        assertEquals("Feeling great", result.getNote());
        verify(moodHistoryRepository).save(any(MoodHistory.class));
    }

    @Test
    void trackMood_shouldThrowAccessDeniedWhenTrackingForOtherUser() {
        // currentUserId=2, но userId=1 — чужой аккаунт
        assertThrows(AccessDeniedException.class,
                () -> moodHistoryService.trackMood(1L, 1L, "note", 2L));

        verify(moodHistoryRepository, never()).save(any());
    }

    @Test
    void trackMood_shouldThrowWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> moodHistoryService.trackMood(99L, 1L, "note", 99L));
    }

    @Test
    void trackMood_shouldThrowWhenMoodNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(moodRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> moodHistoryService.trackMood(1L, 99L, "note", 1L));
    }

    // ===== deleteHistory =====

    @Test
    void deleteHistory_shouldDeleteForOwner() {
        when(moodHistoryRepository.findById(5L)).thenReturn(Optional.of(history));

        assertDoesNotThrow(() -> moodHistoryService.deleteHistory(5L, 1L));
        verify(moodHistoryRepository).delete(history);
    }

    @Test
    void deleteHistory_shouldThrowAccessDeniedForNonOwner() {
        when(moodHistoryRepository.findById(5L)).thenReturn(Optional.of(history));

        assertThrows(AccessDeniedException.class,
                () -> moodHistoryService.deleteHistory(5L, 99L));
        verify(moodHistoryRepository, never()).delete(any());
    }

    @Test
    void deleteHistory_shouldThrowWhenNotFound() {
        when(moodHistoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> moodHistoryService.deleteHistory(999L, 1L));
    }

    // ===== getHistoryByUserId =====

    @Test
    void getHistoryByUserId_shouldReturnList() {
        when(moodHistoryRepository.findByUserId(1L)).thenReturn(List.of(history));

        List<MoodHistoryDto> result = moodHistoryService.getHistoryByUserId(1L);

        assertEquals(1, result.size());
        assertEquals("Happy", result.get(0).getMoodName());
        assertEquals("😊", result.get(0).getMoodEmoji());
    }

    @Test
    void getHistoryByUserId_shouldReturnEmptyList() {
        when(moodHistoryRepository.findByUserId(1L)).thenReturn(List.of());

        List<MoodHistoryDto> result = moodHistoryService.getHistoryByUserId(1L);

        assertTrue(result.isEmpty());
    }
}
