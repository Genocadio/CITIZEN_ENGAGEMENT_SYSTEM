package com.genoyves.ces.repository;

import com.genoyves.ces.entity.Issue;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.IssueStatus;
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
public interface IssueRepository extends JpaRepository<Issue, Long> {

    Page<Issue> findByCreatedById(Long createdById, Pageable pageable);

    Page<Issue> findByAssignedToId(Long assignedToId, Pageable pageable);

    Page<Issue> findByLanguage(Language language, Pageable pageable);

    Page<Issue> findByCategory(String category, Pageable pageable);

    @Query("SELECT i FROM Issue i WHERE i.title LIKE %:query% OR i.category LIKE %:query% OR i.ticketId LIKE %:query%")
    Page<Issue> searchIssues(@Param("query") String query, Pageable pageable);

    @Query("SELECT i FROM Issue i WHERE i.title LIKE %:keyword% OR i.description LIKE %:keyword%")
    Page<Issue> findByKeyword(@Param("keyword") String keyword, Pageable pageable);

    Page<Issue> findByCreatedByIdAndLanguage(Long createdById, Language language, Pageable pageable);

    @Query("SELECT i FROM Issue i WHERE SIZE(i.likes) > :minLikes")
    Page<Issue> findPopularIssues(@Param("minLikes") int minLikes, Pageable pageable);

    @Query("SELECT i FROM Issue i WHERE i.location.id = :locationId")
    List<Issue> findByLocationId(@Param("locationId") Long locationId);

    @Query("SELECT i FROM Issue i WHERE i.createdAt >= :startDate AND i.createdAt <= :endDate")
    List<Issue> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);

    List<Issue> findByCreatedBy(User createdBy);

    List<Issue> findByAssignedTo(User assignedTo);

    List<Issue> findByLanguage(Language language);

    List<Issue> findByCategory(String category);

    @Query("SELECT i FROM Issue i WHERE i.title LIKE %:keyword% OR i.description LIKE %:keyword%")
    List<Issue> findByKeyword(@Param("keyword") String keyword);

    List<Issue> findByCreatedByIdAndLanguage(Long createdById, Language language);

    @Query("SELECT i FROM Issue i WHERE SIZE(i.likes) > :minLikes")
    List<Issue> findPopularIssues(@Param("minLikes") int minLikes);

    @Query("SELECT COUNT(i) FROM Issue i WHERE i.assignedTo.id = :assignedToId")
    long countByAssignedToId(@Param("assignedToId") Long assignedToId);

    @Query("SELECT COUNT(i) FROM Issue i WHERE i.assignedTo.id = :assignedToId AND i.issueStatus = :status")
    long countByAssignedToIdAndIssueStatus(@Param("assignedToId") Long assignedToId, @Param("status") IssueStatus status);

    @Query("SELECT COUNT(i) FROM Issue i WHERE i.createdBy.id = :createdById")
    long countByCreatedById(@Param("createdById") Long createdById);
}