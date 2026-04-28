package ru.ssau.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class EntryDto {
    private Long id;
    private Long userId;
    private String moodName;
    private String moodEmoji;
    private LocalDateTime createdAt;

    @NotBlank(message = "Заголовок обязателен")
    @Size(max = 200, message = "Заголовок не более 200 символов")
    private String title;

    @NotBlank(message = "Содержимое обязательно")
    private String content;

    private Long[] tagIds;

    public EntryDto() {}

    public EntryDto(Long id, String title, String content, String moodName,
                    String moodEmoji, Long userId, LocalDateTime createdAt, Long[] tagIds) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.moodName = moodName;
        this.moodEmoji = moodEmoji;
        this.userId = userId;
        this.createdAt = createdAt;
        this.tagIds = tagIds;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getMoodName() { return moodName; }
    public void setMoodName(String moodName) { this.moodName = moodName; }
    public String getMoodEmoji() { return moodEmoji; }
    public void setMoodEmoji(String moodEmoji) { this.moodEmoji = moodEmoji; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Long[] getTagIds() { return tagIds; }
    public void setTagIds(Long[] tagIds) { this.tagIds = tagIds; }
}
