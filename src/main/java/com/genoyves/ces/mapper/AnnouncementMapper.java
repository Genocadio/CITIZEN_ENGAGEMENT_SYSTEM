package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.request.AnnouncementRequestDto;
import com.genoyves.ces.dto.response.AnnouncementResponseDto;
import com.genoyves.ces.entity.Announcement;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.PostType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class AnnouncementMapper {

    @Autowired
    private AttachmentMapper attachmentMapper;

    public Announcement toEntity(AnnouncementRequestDto dto) {
        return Announcement.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .language(dto.getLanguage())
                .endTime(dto.getEndTime())
                .build();
    }

    public AnnouncementResponseDto toResponseDto(Announcement announcement, User currentUser) {
        AnnouncementResponseDto dto = new AnnouncementResponseDto();
        dto.setId(announcement.getId());
        dto.setTitle(announcement.getTitle());
        dto.setDescription(announcement.getDescription());
        dto.setLanguage(announcement.getLanguage());
        dto.setViewCount(announcement.getViewers() != null ? announcement.getViewers().size() : 0);
        // FIX: Add null check for viewers set before calling contains()
        dto.setHasViewed(currentUser != null && announcement.getViewers() != null && announcement.getViewers().contains(currentUser));
        dto.setCreatedAt(announcement.getCreatedAt());
        dto.setUpdatedAt(announcement.getUpdatedAt());
        dto.setEndTime(announcement.getEndTime());
        dto.setActive(announcement.isActive());

        if (announcement.getAttachments() != null) {
            dto.setAttachments(announcement.getAttachments().stream()
                    .map(attachmentMapper::toResponseDto)
                    .collect(Collectors.toSet()));
        }

        return dto;
    }

    public void updateEntity(Announcement announcement, AnnouncementRequestDto dto) {
        announcement.setTitle(dto.getTitle());
        announcement.setDescription(dto.getDescription());
        announcement.setLanguage(dto.getLanguage());
        announcement.setEndTime(dto.getEndTime());
    }
}