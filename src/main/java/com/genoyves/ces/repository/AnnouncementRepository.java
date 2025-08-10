package com.genoyves.ces.repository;

import com.genoyves.ces.entity.Announcement;
import com.genoyves.ces.enums.Language;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @Query("SELECT a FROM Announcement a WHERE a.endTime > :now ORDER BY a.createdAt DESC")
    List<Announcement> findActiveAnnouncements(@Param("now") LocalDateTime now);

    Page<Announcement> findByLanguage(Language language, Pageable pageable);

    @Query("SELECT a FROM Announcement a WHERE a.title LIKE %:keyword% OR a.description LIKE %:keyword%")
    Page<Announcement> findByTitleOrDescriptionContaining(@Param("keyword") String keyword, Pageable pageable);
}