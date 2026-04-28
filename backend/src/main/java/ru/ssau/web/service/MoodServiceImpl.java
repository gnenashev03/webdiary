package ru.ssau.web.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ssau.web.dto.MoodDto;
import ru.ssau.web.entity.Mood;
import ru.ssau.web.repository.MoodRepository;
import ru.ssau.web.Interfaces.MoodServiceInterface;

import java.util.List;

@Service
public class MoodServiceImpl implements MoodServiceInterface {

    private final MoodRepository moodRepository;

    public MoodServiceImpl(MoodRepository moodRepository) {
        this.moodRepository = moodRepository;
    }

    private MoodDto toDto(Mood mood) {
        return new MoodDto(mood.getId(), mood.getName(), mood.getEmoji(), null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MoodDto> getAllMoods() {
        return moodRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MoodDto getMoodById(Long id) {
        Mood mood = moodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mood not found: " + id));
        return toDto(mood);
    }

    @Override
    @Transactional
    public MoodDto createMood(MoodDto dto) {
        if (moodRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Mood already exists: " + dto.getName());
        }
        Mood mood = new Mood();
        mood.setName(dto.getName());
        mood.setEmoji(dto.getEmoji());
        return toDto(moodRepository.save(mood));
    }

    @Override
    @Transactional
    public MoodDto updateMood(Long id, MoodDto dto) {
        Mood mood = moodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mood not found: " + id));

        if (dto.getName() != null) mood.setName(dto.getName());
        if (dto.getEmoji() != null) mood.setEmoji(dto.getEmoji());

        return toDto(moodRepository.save(mood));
    }

    @Override
    @Transactional
    public void deleteMood(Long id) {
        if (!moodRepository.existsById(id)) {
            throw new RuntimeException("Mood not found: " + id);
        }
        moodRepository.deleteById(id);
    }
}