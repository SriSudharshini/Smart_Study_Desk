package com.studydesk.smart_study_desk.repository;

import com.studydesk.smart_study_desk.entity.StudyTopic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StudyTopicRepository extends JpaRepository<StudyTopic, Long> {

    List<StudyTopic> findByUserId(Long userId);

    List<StudyTopic> findByUserIdAndSubject(Long userId, String subject);

    List<StudyTopic> findByUserIdAndIsCompleted(Long userId, Boolean isCompleted);

    @Query("SELECT t FROM StudyTopic t WHERE t.user.id = :userId AND " +
            "t.targetDate < :currentDate AND t.isCompleted = false")
    List<StudyTopic> findOverdueTopics(@Param("userId") Long userId, @Param("currentDate") LocalDate currentDate);

    @Query("SELECT DISTINCT t.subject FROM StudyTopic t WHERE t.user.id = :userId AND t.subject IS NOT NULL")
    List<String> findDistinctSubjectsByUserId(@Param("userId") Long userId);

    @Query("SELECT AVG(t.completionPercentage) FROM StudyTopic t WHERE t.user.id = :userId")
    Double findAverageCompletionByUserId(@Param("userId") Long userId);

    Long countByUserId(Long userId);

    Long countByUserIdAndIsCompleted(Long userId, Boolean isCompleted);
}