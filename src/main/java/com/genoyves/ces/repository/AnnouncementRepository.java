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

    @Query("SELECT COUNT(a) FROM Announcement a WHERE a.createdBy.id = :userId")
    long countByCreatedById(@Param("userId") Long userId);

    @Query("SELECT COUNT(v) FROM Announcement a JOIN a.viewers v WHERE a.createdBy.id = :userId")
    long countTotalViewsForUserAnnouncements(@Param("userId") Long userId);

    @Query("SELECT COUNT(a) FROM Announcement a WHERE a.createdBy.id = :userId AND a.endTime > :now")
    long countActiveAnnouncementsByUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);
}