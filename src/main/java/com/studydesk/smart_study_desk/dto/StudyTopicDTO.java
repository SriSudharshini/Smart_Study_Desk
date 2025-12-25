package com.studydesk.smart_study_desk.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudyTopicDTO {

    private Long id;

    @NotBlank
    @Size(max = 200)
    private String name;

    private String description;

    @NotBlank
    @Size(max = 100)
    private String subject;

    @Min(0)
    @Max(100)
    private Integer completionPercentage;

    private LocalDate targetDate;

    private Boolean isCompleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}