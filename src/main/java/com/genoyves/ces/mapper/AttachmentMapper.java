package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.request.AttachmentRequestDto;
import com.genoyves.ces.dto.response.AttachmentResponseDto;
import com.genoyves.ces.entity.Attachment;
import com.genoyves.ces.enums.PostType;
import org.springframework.stereotype.Component;

@Component
public class AttachmentMapper {

    public Attachment toEntity(AttachmentRequestDto dto, Long parentId, PostType parentType) {
        Attachment attachment = new Attachment();
        attachment.setUrl(dto.getUrl());
        attachment.setType(dto.getType());
        attachment.setDescription(dto.getDescription());
        attachment.setParentId(parentId);
        attachment.setParentType(parentType);
        return attachment;
    }

    public AttachmentResponseDto toResponseDto(Attachment attachment) {
        AttachmentResponseDto dto = new AttachmentResponseDto();
        dto.setId(attachment.getId());
        dto.setUrl(attachment.getUrl());
        dto.setType(attachment.getType());
        dto.setDescription(attachment.getDescription());
        return dto;
    }
}