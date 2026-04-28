package ru.ssau.web.Interfaces;

import ru.ssau.web.dto.MoodDto;
import java.util.List;

public interface MoodServiceInterface {
    List<MoodDto> getAllMoods();
    MoodDto getMoodById(Long id);

    // ADMIN ONLY
    MoodDto createMood(MoodDto dto);
    MoodDto updateMood(Long id, MoodDto dto);
    void deleteMood(Long id);
}