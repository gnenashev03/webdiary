package ru.ssau.web.dto;

import java.time.LocalDateTime;

public class MoodHistoryDto {

    private Long id;
    private Long userId;
    private String moodName;    // Для отображения
    private String moodEmoji;   // Для отображения
    private LocalDateTime trackedAt;
    private String note;

    public MoodHistoryDto() {}

    // Конструктор для ответа (из Entity)
    public MoodHistoryDto(Long id, Long userId, String moodName, String moodEmoji, LocalDateTime trackedAt, String note) {
        this.id = id;
        this.userId = userId;
        this.moodName = moodName;
        this.moodEmoji = moodEmoji;
        this.trackedAt = trackedAt;
        this.note = note;
    }

    // Конструктор для запроса (создание записи в истории)
    public MoodHistoryDto(Long moodId, String note) {
        this.moodName = null; // moodId передаём отдельно или в другом поле
        this.moodEmoji = null;
        this.note = note;
    }

    // ===== Геттеры и Сеттеры =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getMoodName() { return moodName; }
    public void setMoodName(String moodName) { this.moodName = moodName; }

    public String getMoodEmoji() { return moodEmoji; }
    public void setMoodEmoji(String moodEmoji) { this.moodEmoji = moodEmoji; }

    public LocalDateTime getTrackedAt() { return trackedAt; }
    public void setTrackedAt(LocalDateTime trackedAt) { this.trackedAt = trackedAt; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}