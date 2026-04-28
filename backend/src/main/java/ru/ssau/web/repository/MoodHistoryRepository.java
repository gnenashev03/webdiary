package ru.ssau.web.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ssau.web.entity.MoodHistory;
import java.util.List;

public interface MoodHistoryRepository extends JpaRepository<MoodHistory, Long> {
    List<MoodHistory> findByUserId(Long userId);
}