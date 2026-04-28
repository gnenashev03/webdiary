package ru.ssau.web.dto;


import java.time.LocalDateTime;

public class MediaDto {

    // Для ответа
    private Long id;
    private Long entryId;
    private String fileName;
    private String filePath;
    private String fileType;
    private LocalDateTime uploadedAt; // Можно String или LocalDateTime

    // Для запроса (загрузка)
    private String originalFileName; // имя файла от клиента
    private String fileTypeHint;     // подсказка типа (если не определили автоматически)

    // ===== Конструкторы =====
    public MediaDto() {}

    // Для ответа (из Entity)
    public MediaDto(Long id, Long entryId, String fileName, String filePath,
                    String fileType, LocalDateTime uploadedAt) {
        this.id = id;
        this.entryId = entryId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileType = fileType;
        this.uploadedAt=uploadedAt;
    }

    // Для запроса (создание)
    public MediaDto(String originalFileName, String fileTypeHint) {
        this.originalFileName = originalFileName;
        this.fileTypeHint = fileTypeHint;
    }

    // ===== Геттеры/Сеттеры =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getEntryId() { return entryId; }
    public void setEntryId(Long entryId) { this.entryId = entryId; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }

    public String getFileTypeHint() { return fileTypeHint; }
    public void setFileTypeHint(String fileTypeHint) { this.fileTypeHint = fileTypeHint; }
}