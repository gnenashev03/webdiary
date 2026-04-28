package ru.ssau.web.service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ssau.web.dto.EntryDto;
import ru.ssau.web.entity.Entry;
import ru.ssau.web.entity.Mood;
import ru.ssau.web.entity.User;
import ru.ssau.web.repository.EntryRepository;
import ru.ssau.web.repository.MoodRepository;
import ru.ssau.web.repository.UserRepository;
import ru.ssau.web.Interfaces.EntryServiceInterface;

import java.util.List;

@Service
public class EntryServiceImpl implements EntryServiceInterface {

    private final EntryRepository entryRepository;
    private final UserRepository userRepository;
    private final MoodRepository moodRepository;

    public EntryServiceImpl(EntryRepository entryRepository, UserRepository userRepository, MoodRepository moodRepository) {
        this.entryRepository = entryRepository;
        this.userRepository = userRepository;
        this.moodRepository = moodRepository;
    }

    private EntryDto toDto(Entry entry) {
        return new EntryDto(
                entry.getId(), entry.getTitle(), entry.getContent(),
                entry.getMood() != null ? entry.getMood().getName() : null,
                entry.getMood() != null ? entry.getMood().getEmoji() : null,
                entry.getUser().getId(), entry.getCreatedAt(), null
        );
    }

    @Override
    @Transactional
    public EntryDto createEntry(Long userId, EntryDto dto) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Mood mood = dto.getMoodName() != null
                ? moodRepository.findByName(dto.getMoodName()).orElse(null) : null;

        Entry entry = new Entry();
        entry.setUser(author);
        entry.setMood(mood);
        entry.setTitle(dto.getTitle());
        entry.setContent(dto.getContent());

        return toDto(entryRepository.save(entry));
    }

    @Override
    @Transactional(readOnly = true)
    public EntryDto getEntryById(Long entryId, String currentUsername) {
        Entry entry = entryRepository.findById(entryId)
                .orElseThrow(() -> new RuntimeException("Entry not found"));

        if (!entry.getUser().getUsername().equals(currentUsername)) {
            throw new AccessDeniedException("Access denied");
        }

        return toDto(entry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EntryDto> getEntriesByUserId(Long userId) {
        return entryRepository.findByUserId(userId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public EntryDto updateEntry(Long entryId, EntryDto dto, Long currentUserId) {
        Entry entry = entryRepository.findById(entryId)
                .orElseThrow(() -> new RuntimeException("Entry not found"));

        // 🔐 Проверка: только владелец может редактировать
        if (!entry.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only edit your own entries");
        }

        if (dto.getTitle() != null) entry.setTitle(dto.getTitle());
        if (dto.getContent() != null) entry.setContent(dto.getContent());
        // mood обновляем при необходимости

        return toDto(entryRepository.save(entry));
    }

    @Override
    @Transactional
    public void deleteEntry(Long entryId, Long currentUserId) {
        Entry entry = entryRepository.findById(entryId)
                .orElseThrow(() -> new RuntimeException("Entry not found"));

        // 🔐 Проверка: только владелец может удалять
        if (!entry.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only delete your own entries");
        }

        entryRepository.delete(entry);
    }

    // ===== ADMIN METHODS =====

    @Override
    @Transactional(readOnly = true)
    public List<EntryDto> getAllEntries() {
        return entryRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EntryDto getEntryByIdAdmin(Long entryId) {
        Entry entry = entryRepository.findById(entryId)
                .orElseThrow(() -> new RuntimeException("Entry not found"));
        return toDto(entry);
    }
    @Override
    public EntryDto getEntryById(Long id) {
        Entry entry = entryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entry not found"));
        return toDto(entry);
    }
    @Override
    @Transactional
    public void deleteEntryAdmin(Long entryId) {
        if (!entryRepository.existsById(entryId)) {
            throw new RuntimeException("Entry not found");
        }
        entryRepository.deleteById(entryId);
    }
}
