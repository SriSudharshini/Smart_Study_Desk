package com.studydesk.smart_study_desk.service;

import com.studydesk.smart_study_desk.dto.DashboardStatsDTO;
import com.studydesk.smart_study_desk.entity.Flashcard;
import com.studydesk.smart_study_desk.repository.FlashcardRepository;
import com.studydesk.smart_study_desk.repository.NoteRepository;
import com.studydesk.smart_study_desk.repository.StudyTopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final NoteRepository noteRepository;
    private final FlashcardRepository flashcardRepository;
    private final StudyTopicRepository studyTopicRepository;

    public DashboardStatsDTO getDashboardStats(Long userId) {
        Long totalNotes = noteRepository.countByUserId(userId);
        Long totalFlashcards = flashcardRepository.countByUserId(userId);
        Long totalTopics = studyTopicRepository.countByUserId(userId);

        Long masteredFlashcards = flashcardRepository.countByUserIdAndStatus(userId, Flashcard.FlashcardStatus.MASTERED);
        Long needsReviewFlashcards = flashcardRepository.countByUserIdAndStatus(userId, Flashcard.FlashcardStatus.NEEDS_REVIEW);

        Long completedTopics = studyTopicRepository.countByUserIdAndIsCompleted(userId, true);
        Double averageCompletion = studyTopicRepository.findAverageCompletionByUserId(userId);

        return DashboardStatsDTO.builder()
                .totalNotes(totalNotes)
                .totalFlashcards(totalFlashcards)
                .totalTopics(totalTopics)
                .masteredFlashcards(masteredFlashcards)
                .needsReviewFlashcards(needsReviewFlashcards)
                .completedTopics(completedTopics)
                .averageTopicCompletion(averageCompletion != null ? averageCompletion : 0.0)
                .build();
    }
}