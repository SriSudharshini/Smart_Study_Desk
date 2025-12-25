package com.studydesk.smart_study_desk.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "flashcards", indexes = {
        @Index(name = "idx_flashcard_user", columnList = "user_id"),
        @Index(name = "idx_flashcard_subject", columnList = "subject"),
        @Index(name = "idx_flashcard_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Flashcard extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 500)
    @Column(nullable = false, columnDefinition = "TEXT")
    private String question;

    @NotBlank
    @Column(nullable = false, columnDefinition = "TEXT")
    private String answer;

    @Size(max = 100)
    private String subject;

    @Column(name = "tags")
    private String tags; // Comma-separated tags

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Builder.Default
    private FlashcardStatus status = FlashcardStatus.NEEDS_REVIEW;

    @Column(name = "review_count")
    @Builder.Default
    private Integer reviewCount = 0;

    @Column(name = "source_note_id")
    private Long sourceNoteId; // If auto-generated from a note

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public enum FlashcardStatus {
        NEEDS_REVIEW,
        MASTERED
    }

    // Helper method to increment review count
    public void incrementReviewCount() {
        this.reviewCount = (this.reviewCount == null ? 0 : this.reviewCount) + 1;
    }

    // Helper method to get tags as array
    public String[] getTagsArray() {
        if (tags == null || tags.isEmpty()) {
            return new String[0];
        }
        return tags.split(",");
    }
}