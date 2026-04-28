package ru.ssau.web.Interfaces;

import ru.ssau.web.dto.MoodHistoryDto;

import java.util.List;

public interface MoodHistoryServiceInterface {
    List<MoodHistoryDto> getHistoryByUserId(Long userId);
    MoodHistoryDto trackMood(Long userId, Long moodId, String note, Long currentUserId);
    void deleteHistory(Long historyId, Long currentUserId);
}