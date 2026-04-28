package ru.ssau.web.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ssau.web.dto.TagDto;
import ru.ssau.web.entity.Tag;
import ru.ssau.web.entity.User;
import ru.ssau.web.repository.TagRepository;
import ru.ssau.web.repository.UserRepository;
import ru.ssau.web.Interfaces.TagServiceInterface;

import java.util.List;

@Service
public class TagServiceImpl implements TagServiceInterface {

    private final TagRepository tagRepository;
    private final UserRepository userRepository;

    public TagServiceImpl(TagRepository tagRepository, UserRepository userRepository) {
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
    }

    private TagDto toDto(Tag tag) {
        return new TagDto(tag.getId(), tag.getName(), tag.getUser().getId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TagDto> getTagsByUserId(Long userId) {
        return tagRepository.findByUserId(userId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public TagDto createTag(Long userId, TagDto dto) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (tagRepository.existsByUserIdAndName(userId, dto.getName())) {
            throw new RuntimeException("Tag already exists for this user: " + dto.getName());
        }

        Tag tag = new Tag();
        tag.setName(dto.getName());
        tag.setUser(owner);
        return toDto(tagRepository.save(tag));
    }

    @Override
    @Transactional
    public TagDto updateTag(Long tagId, TagDto dto, Long currentUserId) {
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found"));

        if (!tag.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only edit your own tags");
        }

        if (dto.getName() != null) tag.setName(dto.getName());
        return toDto(tagRepository.save(tag));
    }

    @Override
    @Transactional
    public void deleteTag(Long tagId, Long currentUserId) {
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found"));

        if (!tag.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only delete your own tags");
        }

        tagRepository.delete(tag);
    }
}