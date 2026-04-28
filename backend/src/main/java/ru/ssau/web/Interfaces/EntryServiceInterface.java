package ru.ssau.web.Interfaces;

import org.springframework.transaction.annotation.Transactional;
import ru.ssau.web.dto.EntryDto;

import java.util.List;

public interface EntryServiceInterface {
    EntryDto createEntry(Long userId, EntryDto dto);
    EntryDto getEntryById(Long Id);

    @Transactional(readOnly = true)
    EntryDto getEntryById(Long entryId, String currentUsername);

    List<EntryDto> getEntriesByUserId(Long userId);
    EntryDto updateEntry(Long entryId, EntryDto dto, Long currentUserId);
    void deleteEntry(Long entryId, Long currentUserId);

    // ADMIN ONLY
    List<EntryDto> getAllEntries();
    EntryDto getEntryByIdAdmin(Long entryId);
    void deleteEntryAdmin(Long entryId);
}
