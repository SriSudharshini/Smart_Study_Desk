package com.studydesk.smart_study_desk.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "notes", indexes = {
        @Index(name = "idx_note_user", columnList = "user_id"),
        @Index(name = "idx_note_subject", columnList = "subject"),
        @Index(name = "idx_note_favorite", columnList = "is_favorite")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Note extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Size(max = 100)
    private String subject;

    @Column(name = "tags")
    private String tags; // Comma-separated tags

    @Column(name = "is_favorite")
    @Builder.Default
    private Boolean isFavorite = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Helper method to get tags as array
    public String[] getTagsArray() {
        if (tags == null || tags.isEmpty()) {
            return new String[0];
        }
        return tags.split(",");
    }
}