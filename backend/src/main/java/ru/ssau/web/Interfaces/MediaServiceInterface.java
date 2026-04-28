package ru.ssau.web.Interfaces;

import org.springframework.web.multipart.MultipartFile;
import ru.ssau.web.dto.MediaDto;

import java.util.List;

public interface MediaServiceInterface {
    List<MediaDto> getMediaByEntryId(Long entryId);
    MediaDto uploadMedia(Long entryId, MultipartFile file, Long currentUserId);
    void deleteMedia(Long mediaId, Long currentUserId);
}