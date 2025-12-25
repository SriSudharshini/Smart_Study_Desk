package com.studydesk.smart_study_desk.repository;

import com.studydesk.smart_study_desk.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByUserId(Long userId);

    List<Note> findByUserIdAndSubject(Long userId, String subject);

    List<Note> findByUserIdAndIsFavorite(Long userId, Boolean isFavorite);

    @Query("SELECT n FROM Note n WHERE n.user.id = :userId AND " +
            "(LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(n.tags) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Note> searchNotes(@Param("userId") Long userId, @Param("keyword") String keyword);

    @Query("SELECT DISTINCT n.subject FROM Note n WHERE n.user.id = :userId AND n.subject IS NOT NULL")
    List<String> findDistinctSubjectsByUserId(@Param("userId") Long userId);

    Long countByUserId(Long userId);
}