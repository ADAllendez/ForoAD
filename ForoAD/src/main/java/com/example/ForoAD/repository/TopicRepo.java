package com.example.ForoAD.repository;

import com.example.ForoAD.entity.Topic;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicRepo extends JpaRepository <Topic,Long>{
    boolean existsByTitleAndAuthorId(String title, Long authorId);
    Page<Topic> findByAuthorId(Long authorId, Pageable pageable);
    Page<Topic> findByTitleContainingIgnoreCaseOrMessageContainingIgnoreCase(
            String q1, String q2, Pageable pageable);

    Page<Topic> findByCourseIgnoreCase(String course, Pageable pageable);
}
