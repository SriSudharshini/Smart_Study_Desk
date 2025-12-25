package com.studydesk.smart_study_desk.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "study_topics", indexes = {
        @Index(name = "idx_topic_user", columnList = "user_id"),
        @Index(name = "idx_topic_subject", columnList = "subject"),
        @Index(name = "idx_topic_completed", columnList = "is_completed")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudyTopic extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Size(max = 100)
    @Column(nullable = false)
    private String subject;

    @Min(0)
    @Max(100)
    @Column(name = "completion_percentage")
    @Builder.Default
    private Integer completionPercentage = 0;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "is_completed")
    @Builder.Default
    private Boolean isCompleted = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Helper method to mark as complete
    public void markAsComplete() {
        this.isCompleted = true;
        this.completionPercentage = 100;
    }

    // Check if overdue
    public boolean isOverdue() {
        if (targetDate == null || isCompleted) {
            return false;
        }
        return LocalDate.now().isAfter(targetDate);
    }
}