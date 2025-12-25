package com.studydesk.smart_study_desk.dto;

import com.studydesk.smart_study_desk.entity.Flashcard;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FlashcardDTO {

    private Long id;

    @NotBlank
    @Size(max = 500)
    private String question;

    @NotBlank
    private String answer;

    @Size(max = 100)
    private String subject;

    private String tags;

    private Flashcard.FlashcardStatus status;

    private Integer reviewCount;

    private Long sourceNoteId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}