package com.studydesk.smart_study_desk.dto;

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
public class NoteDTO {

    private Long id;

    @NotBlank
    @Size(max = 200)
    private String title;

    private String content;

    @Size(max = 100)
    private String subject;

    private String tags;

    private Boolean isFavorite;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}