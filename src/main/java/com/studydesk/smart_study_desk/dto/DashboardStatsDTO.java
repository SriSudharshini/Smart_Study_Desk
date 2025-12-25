package com.studydesk.smart_study_desk.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDTO {

    private Long totalNotes;
    private Long totalFlashcards;
    private Long totalTopics;
    private Long masteredFlashcards;
    private Long needsReviewFlashcards;
    private Long completedTopics;
    private Double averageTopicCompletion;
}