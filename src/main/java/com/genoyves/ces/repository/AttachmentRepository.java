package com.genoyves.ces.repository;

import com.genoyves.ces.entity.Attachment;
import com.genoyves.ces.enums.PostType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    List<Attachment> findByParentIdAndParentType(Long parentId, PostType parentType);

    void deleteByParentIdAndParentType(Long parentId, PostType parentType);
}