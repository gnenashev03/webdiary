package ru.ssau.web.Interfaces;

import ru.ssau.web.dto.TagDto;
import java.util.List;

public interface TagServiceInterface {
    List<TagDto> getTagsByUserId(Long userId);
    TagDto createTag(Long userId, TagDto dto);
    TagDto updateTag(Long tagId, TagDto dto, Long currentUserId);
    void deleteTag(Long tagId, Long currentUserId);
}