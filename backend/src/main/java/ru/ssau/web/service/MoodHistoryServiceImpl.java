package ru.ssau.web.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ssau.web.dto.MoodHistoryDto;
import ru.ssau.web.entity.Mood;
import ru.ssau.web.entity.MoodHistory;
import ru.ssau.web.entity.User;
import ru.ssau.web.repository.MoodHistoryRepository;
import ru.ssau.web.repository.MoodRepository;
import ru.ssau.web.repository.UserRepository;
import ru.ssau.web.Interfaces.MoodHistoryServiceInterface;

import java.util.List;

@Service
public class MoodHistoryServiceImpl implements MoodHistoryServiceInterface {

    private final MoodHistoryRepository moodHistoryRepository;
    private final MoodRepository moodRepository;
    private final UserRepository userRepository;

    public MoodHistoryServiceImpl(MoodHistoryRepository moodHistoryRepository,
                                  MoodRepository moodRepository,
                                  UserRepository userRepository) {
        this.moodHistoryRepository = moodHistoryRepository;
        this.moodRepository = moodRepository;
        this.userRepository = userRepository;
    }

    private MoodHistoryDto toDto(MoodHistory history) {
        return new MoodHistoryDto(
                history.getId(),
                history.getUser().getId(),
                history.getMood() != null ? history.getMood().getName() : null,
                history.getMood() != null ? history.getMood().getEmoji() : null,
                history.getTrackedAt(),
                history.getNote()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MoodHistoryDto> getHistoryByUserId(Long userId) {
        return moodHistoryRepository.findByUserId(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public MoodHistoryDto trackMood(Long userId, Long moodId, String note, Long currentUserId) {
        // Проверка: пользователь может добавлять историю только себе
        if (!userId.equals(currentUserId)) {
            throw new AccessDeniedException("You can only track mood for yourself");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Mood mood = moodRepository.findById(moodId)
                .orElseThrow(() -> new RuntimeException("Mood not found: " + moodId));

        MoodHistory history = new MoodHistory();
        history.setUser(user);
        history.setMood(mood);
        history.setNote(note);

        MoodHistory saved = moodHistoryRepository.save(history);
        return toDto(saved);
    }

    @Override
    @Transactional
    public void deleteHistory(Long historyId, Long currentUserId) {
        MoodHistory history = moodHistoryRepository.findById(historyId)
                .orElseThrow(() -> new RuntimeException("History not found: " + historyId));

        // Проверка: только владелец может удалить свою историю
        if (!history.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only delete your own mood history");
        }

        moodHistoryRepository.delete(history);
    }
}