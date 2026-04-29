package ru.ssau.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import ru.ssau.web.dto.EntryDto;
import ru.ssau.web.entity.Entry;
import ru.ssau.web.entity.Mood;
import ru.ssau.web.entity.User;
import ru.ssau.web.repository.EntryRepository;
import ru.ssau.web.repository.MoodRepository;
import ru.ssau.web.repository.UserRepository;
import ru.ssau.web.service.EntryServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntryServiceImplTest {

    @Mock private EntryRepository entryRepository;
    @Mock private UserRepository userRepository;
    @Mock private MoodRepository moodRepository;

    @InjectMocks
    private EntryServiceImpl entryService;

    private User owner;
    private Entry entry;

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(1L);
        owner.setUsername("owner");
        owner.setEmail("owner@test.com");
        owner.setPasswordHash("hash");

        Mood mood = new Mood();
        mood.setId(1L);
        mood.setName("Happy");
        mood.setEmoji("😊");

        entry = new Entry();
        entry.setId(10L);
        entry.setUser(owner);
        entry.setTitle("Test Entry");
        entry.setContent("Some content");
        entry.setMood(mood);
    }

    // ===== createEntry =====

    @Test
    void createEntry_shouldSaveAndReturnDto() {
        EntryDto dto = new EntryDto(null, "Title", "Content", null, null, null, null, null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(entryRepository.save(any(Entry.class))).thenReturn(entry);

        EntryDto result = entryService.createEntry(1L, dto);

        assertNotNull(result);
        assertEquals("Test Entry", result.getTitle());
        verify(entryRepository, times(1)).save(any(Entry.class));
    }

    @Test
    void createEntry_shouldThrowWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        EntryDto dto = new EntryDto(null, "Title", "Content", null, null, null, null, null);

        assertThrows(RuntimeException.class, () -> entryService.createEntry(99L, dto));
    }

    @Test
    void createEntry_withMoodName_shouldResolveMood() {
        EntryDto dto = new EntryDto(null, "Title", "Content", "Happy", null, null, null, null);
        Mood mood = new Mood(1L, "Happy", "😊");

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(moodRepository.findByName("Happy")).thenReturn(Optional.of(mood));
        when(entryRepository.save(any(Entry.class))).thenReturn(entry);

        EntryDto result = entryService.createEntry(1L, dto);

        assertEquals("Happy", result.getMoodName());
        verify(moodRepository).findByName("Happy");
    }

    // ===== getEntryById =====

    @Test
    void getEntryById_shouldReturnDtoForOwner() {
        when(entryRepository.findById(10L)).thenReturn(Optional.of(entry));

        EntryDto result = entryService.getEntryById(10L, "owner");

        assertNotNull(result);
        assertEquals(10L, result.getId());
    }

    @Test
    void getEntryById_shouldThrowAccessDeniedForNonOwner() {
        when(entryRepository.findById(10L)).thenReturn(Optional.of(entry));

        assertThrows(AccessDeniedException.class,
                () -> entryService.getEntryById(10L, "hacker"));
    }

    @Test
    void getEntryById_shouldThrowWhenNotFound() {
        when(entryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> entryService.getEntryById(999L, "owner"));
    }

    // ===== updateEntry =====

    @Test
    void updateEntry_shouldUpdateTitleAndContent() {
        EntryDto dto = new EntryDto(null, "New Title", "New Content", null, null, null, null, null);

        when(entryRepository.findById(10L)).thenReturn(Optional.of(entry));
        when(entryRepository.save(any(Entry.class))).thenReturn(entry);

        EntryDto result = entryService.updateEntry(10L, dto, 1L);

        assertNotNull(result);
        verify(entryRepository).save(any(Entry.class));
    }

    @Test
    void updateEntry_shouldThrowAccessDeniedForNonOwner() {
        EntryDto dto = new EntryDto(null, "New Title", "Content", null, null, null, null, null);

        when(entryRepository.findById(10L)).thenReturn(Optional.of(entry));

        assertThrows(AccessDeniedException.class,
                () -> entryService.updateEntry(10L, dto, 99L));
    }

    // ===== deleteEntry =====

    @Test
    void deleteEntry_shouldDeleteForOwner() {
        when(entryRepository.findById(10L)).thenReturn(Optional.of(entry));

        assertDoesNotThrow(() -> entryService.deleteEntry(10L, 1L));
        verify(entryRepository).delete(entry);
    }

    @Test
    void deleteEntry_shouldThrowAccessDeniedForNonOwner() {
        when(entryRepository.findById(10L)).thenReturn(Optional.of(entry));

        assertThrows(AccessDeniedException.class,
                () -> entryService.deleteEntry(10L, 99L));
        verify(entryRepository, never()).delete(any());
    }

    @Test
    void deleteEntry_shouldThrowWhenEntryNotFound() {
        when(entryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> entryService.deleteEntry(999L, 1L));
    }

    // ===== getEntriesByUserId =====

    @Test
    void getEntriesByUserId_shouldReturnList() {
        when(entryRepository.findByUserId(1L)).thenReturn(List.of(entry));

        List<EntryDto> result = entryService.getEntriesByUserId(1L);

        assertEquals(1, result.size());
        assertEquals("Test Entry", result.get(0).getTitle());
    }

    @Test
    void getEntriesByUserId_shouldReturnEmptyListWhenNoEntries() {
        when(entryRepository.findByUserId(1L)).thenReturn(List.of());

        List<EntryDto> result = entryService.getEntriesByUserId(1L);

        assertTrue(result.isEmpty());
    }

    // ===== admin methods =====

    @Test
    void deleteEntryAdmin_shouldDeleteExistingEntry() {
        when(entryRepository.existsById(10L)).thenReturn(true);

        assertDoesNotThrow(() -> entryService.deleteEntryAdmin(10L));
        verify(entryRepository).deleteById(10L);
    }

    @Test
    void deleteEntryAdmin_shouldThrowWhenNotFound() {
        when(entryRepository.existsById(999L)).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> entryService.deleteEntryAdmin(999L));
    }

    @Test
    void getAllEntries_shouldReturnAllEntries() {
        when(entryRepository.findAll()).thenReturn(List.of(entry));

        List<EntryDto> result = entryService.getAllEntries();

        assertEquals(1, result.size());
    }
}
