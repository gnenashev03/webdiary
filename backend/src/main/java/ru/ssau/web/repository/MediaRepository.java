package ru.ssau.web.repository;

import ru.ssau.web.entity.Media;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MediaRepository extends JpaRepository<Media, Long> {
    List<Media> findByEntryId(Long entryId);  // Все файлы записи
    void deleteByEntryId(Long entryId);       // Удалить все файлы записи (для cascade)
}