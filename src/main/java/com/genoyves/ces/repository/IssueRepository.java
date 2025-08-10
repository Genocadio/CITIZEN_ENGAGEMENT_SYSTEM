package com.genoyves.ces.repository;

import com.genoyves.ces.entity.Issue;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.Language;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findByCreatedBy(User createdBy);

    List<Issue> findByAssignedTo(User assignedTo);

    List<Issue> findByLanguage(Language language);

    List<Issue> findByCategory(String category);

    @Query("SELECT i FROM Issue i WHERE i.title LIKE %:keyword% OR i.description LIKE %:keyword%")
    List<Issue> findByKeyword(@Param("keyword") String keyword);

    List<Issue> findByCreatedByIdAndLanguage(Long createdById, Language language);

    @Query("SELECT i FROM Issue i WHERE SIZE(i.likes) > :minLikes")
    List<Issue> findPopularIssues(@Param("minLikes") int minLikes);
}