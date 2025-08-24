package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.AnnouncementRequestDto;
import com.genoyves.ces.dto.response.AnnouncementResponseDto;
import com.genoyves.ces.entity.Announcement;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.Language;
import com.genoyves.ces.exception.ResourceNotFoundException;
import com.genoyves.ces.mapper.AnnouncementMapper;
import com.genoyves.ces.repository.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final AnnouncementMapper announcementMapper;


    @Transactional
    public AnnouncementResponseDto createAnnouncement(AnnouncementRequestDto requestDto, User currentUser) {
        Announcement announcement = announcementMapper.toEntity(requestDto);
        announcement.setCreatedBy(currentUser);
        Announcement savedAnnouncement = announcementRepository.save(announcement);
        return announcementMapper.toResponseDto(savedAnnouncement, currentUser);
    }

    @Transactional(readOnly = true)
    public AnnouncementResponseDto getAnnouncementById(Long id, User currentUser) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with id: " + id));
        return announcementMapper.toResponseDto(announcement, currentUser);
    }

    @Transactional(readOnly = true)
    public Page<AnnouncementResponseDto> getAllAnnouncements(Pageable pageable, User currentUser) {
        Page<Announcement> announcements = announcementRepository.findAll(pageable);
        return announcements.map(announcement -> announcementMapper.toResponseDto(announcement, currentUser));
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponseDto> getActiveAnnouncements(User currentUser) {
        List<Announcement> activeAnnouncements = announcementRepository.findActiveAnnouncements(LocalDateTime.now());
        return activeAnnouncements.stream()
                .map(announcement -> announcementMapper.toResponseDto(announcement, currentUser))
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<AnnouncementResponseDto> getAnnouncementsByLanguage(Language language, Pageable pageable, User currentUser) {
        Page<Announcement> announcements = announcementRepository.findByLanguage(language, pageable);
        return announcements.map(announcement -> announcementMapper.toResponseDto(announcement, currentUser));
    }

    @Transactional(readOnly = true)
    public Page<AnnouncementResponseDto> searchAnnouncements(String keyword, Pageable pageable, User currentUser) {
        Page<Announcement> announcements = announcementRepository.findByTitleOrDescriptionContaining(keyword, pageable);
        return announcements.map(announcement -> announcementMapper.toResponseDto(announcement, currentUser));
    }

    @Transactional
    public AnnouncementResponseDto updateAnnouncement(Long id, AnnouncementRequestDto requestDto, User currentUser) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with id: " + id));

        announcementMapper.updateEntity(announcement, requestDto);
        Announcement updatedAnnouncement = announcementRepository.save(announcement);
        return announcementMapper.toResponseDto(updatedAnnouncement, currentUser);
    }

    @Transactional
    public void deleteAnnouncement(Long id) {
        if (!announcementRepository.existsById(id)) {
            throw new ResourceNotFoundException("Announcement not found with id: " + id);
        }
        announcementRepository.deleteById(id);
    }

    @Transactional
    public AnnouncementResponseDto markAsViewed(Long id, User currentUser) {
        Announcement announcement = announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found with id: " + id));

        announcement.getViewers().add(currentUser);
        Announcement savedAnnouncement = announcementRepository.save(announcement);
        return announcementMapper.toResponseDto(savedAnnouncement, currentUser);
    }
}