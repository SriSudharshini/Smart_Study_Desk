package com.studydesk.smart_study_desk.repository;

import com.studydesk.smart_study_desk.entity.Flashcard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FlashcardRepository extends JpaRepository<Flashcard, Long> {

    List<Flashcard> findByUserId(Long userId);

    List<Flashcard> findByUserIdAndSubject(Long userId, String subject);

    List<Flashcard> findByUserIdAndStatus(Long userId, Flashcard.FlashcardStatus status);

    List<Flashcard> findBySourceNoteId(Long sourceNoteId);

    @Query("SELECT f FROM Flashcard f WHERE f.user.id = :userId AND " +
            "(LOWER(f.question) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(f.answer) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(f.tags) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Flashcard> searchFlashcards(@Param("userId") Long userId, @Param("keyword") String keyword);

    @Query("SELECT DISTINCT f.subject FROM Flashcard f WHERE f.user.id = :userId AND f.subject IS NOT NULL")
    List<String> findDistinctSubjectsByUserId(@Param("userId") Long userId);

    Long countByUserId(Long userId);

    Long countByUserIdAndStatus(Long userId, Flashcard.FlashcardStatus status);
}