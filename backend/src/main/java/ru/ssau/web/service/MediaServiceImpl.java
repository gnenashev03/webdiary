package ru.ssau.web.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.ssau.web.dto.MediaDto;
import ru.ssau.web.entity.Entry;
import ru.ssau.web.entity.Media;
import ru.ssau.web.repository.EntryRepository;
import ru.ssau.web.repository.MediaRepository;
import ru.ssau.web.Interfaces.MediaServiceInterface;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class MediaServiceImpl implements MediaServiceInterface {

    private final MediaRepository mediaRepository;
    private final EntryRepository entryRepository;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    public MediaServiceImpl(MediaRepository mediaRepository, EntryRepository entryRepository) {
        this.mediaRepository = mediaRepository;
        this.entryRepository = entryRepository;
    }

    private MediaDto toDto(Media media) {
        return new MediaDto(
                media.getId(),
                media.getEntry().getId(),
                media.getFileName(),
                media.getFilePath(),
                media.getFileType(),
                media.getUploadedAt()
        );
    }

    private String getFileType(String fileName) {
        if (fileName == null) return "unknown";
        String lower = fileName.toLowerCase();
        if (lower.matches(".*\\.(jpg|jpeg|png|gif|webp)$")) return "image";
        if (lower.matches(".*\\.(mp4|avi|mov|webm)$")) return "video";
        if (lower.matches(".*\\.(mp3|wav|ogg|flac)$")) return "audio";
        return "other";
    }

    @Override
    @Transactional(readOnly = true)
    public List<MediaDto> getMediaByEntryId(Long entryId) {
        return mediaRepository.findByEntryId(entryId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public MediaDto uploadMedia(Long entryId, MultipartFile file, Long currentUserId) {
        // 1. Проверяем, что запись существует и принадлежит пользователю
        Entry entry = entryRepository.findById(entryId)
                .orElseThrow(() -> new RuntimeException("Entry not found: " + entryId));

        if (!entry.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only upload media to your own entries");
        }

        // 2. Валидация файла
        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }
        if (file.getSize() > 10 * 1024 * 1024) { // 10 MB
            throw new RuntimeException("File size exceeds 10 MB limit");
        }

        // 3. Генерируем уникальное имя файла
        String originalFileName = file.getOriginalFilename();
        String extension = originalFileName != null && originalFileName.contains(".")
                ? originalFileName.substring(originalFileName.lastIndexOf(".")) : "";
        String fileName = UUID.randomUUID().toString() + extension;

        // 4. Создаём директорию для записи
        Path entryDir = Paths.get(uploadDir).resolve(String.valueOf(entryId));
        try {
            Files.createDirectories(entryDir);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create upload directory: " + e.getMessage());
        }

        // 5. Сохраняем файл на диск
        Path filePath = entryDir.resolve(fileName);
        try {
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + e.getMessage());
        }

        // 6. Сохраняем метаданные в БД
        Media media = new Media();
        media.setEntry(entry);
        media.setFileName(originalFileName != null ? originalFileName : fileName);
        media.setFilePath(filePath.toString());
        media.setFileType(getFileType(originalFileName));

        Media saved = mediaRepository.save(media);
        return toDto(saved);
    }

    @Override
    @Transactional
    public void deleteMedia(Long mediaId, Long currentUserId) {
        Media media = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new RuntimeException("Media not found: " + mediaId));

        // Проверка прав: только владелец записи может удалить медиа
        if (!media.getEntry().getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only delete media from your own entries");
        }

        // 7. Удаляем файл с диска
        try {
            Files.deleteIfExists(Paths.get(media.getFilePath()));
        } catch (IOException e) {
            // Логируем, но не прерываем удаление из БД
            System.err.println("Failed to delete file: " + media.getFilePath());
        }

        mediaRepository.delete(media);
    }
}