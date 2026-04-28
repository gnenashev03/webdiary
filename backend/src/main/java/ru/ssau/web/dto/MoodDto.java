package ru.ssau.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class MoodDto {

    private Long id;
    private LocalDateTime createdAt;

    @Size(min = 2, max = 50, message = "Название должно быть от 2 до 50 символов")
    private String name;

    @Size(max = 10, message = "Эмодзи не может быть длиннее 10 символов")
    private String emoji;

    public MoodDto() {}

    public MoodDto(Long id, String name, String emoji, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.emoji = emoji;
        this.createdAt = createdAt;
    }

    public MoodDto(String name, String emoji) {
        this.name = name;
        this.emoji = emoji;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmoji() { return emoji; }
    public void setEmoji(String emoji) { this.emoji = emoji; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}