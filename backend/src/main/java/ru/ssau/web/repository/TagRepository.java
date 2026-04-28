package ru.ssau.web.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ssau.web.entity.Tag;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {
    List<Tag> findByUserId(Long userId);
    Optional<Tag> findByUserIdAndName(Long userId, String name);
    boolean existsByUserIdAndName(Long userId, String name);
}