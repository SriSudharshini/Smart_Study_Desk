package com.studydesk.smart_study_desk.controller;

import com.studydesk.smart_study_desk.dto.MessageResponse;
import com.studydesk.smart_study_desk.dto.StudyTopicDTO;
import com.studydesk.smart_study_desk.security.UserDetailsImpl;
import com.studydesk.smart_study_desk.service.StudyTopicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class StudyTopicController {

    private final StudyTopicService studyTopicService;

    @PostMapping
    public ResponseEntity<StudyTopicDTO> createStudyTopic(@Valid @RequestBody StudyTopicDTO topicDTO,
                                                          @AuthenticationPrincipal UserDetailsImpl userDetails) {
        StudyTopicDTO createdTopic = studyTopicService.createStudyTopic(topicDTO, userDetails.getId());
        return new ResponseEntity<>(createdTopic, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<StudyTopicDTO>> getAllTopics(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<StudyTopicDTO> topics = studyTopicService.getAllTopicsByUser(userDetails.getId());
        return ResponseEntity.ok(topics);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudyTopicDTO> getTopicById(@PathVariable Long id,
                                                      @AuthenticationPrincipal UserDetailsImpl userDetails) {
        StudyTopicDTO topic = studyTopicService.getTopicById(id, userDetails.getId());
        return ResponseEntity.ok(topic);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudyTopicDTO> updateStudyTopic(@PathVariable Long id,
                                                          @Valid @RequestBody StudyTopicDTO topicDTO,
                                                          @AuthenticationPrincipal UserDetailsImpl userDetails) {
        StudyTopicDTO updatedTopic = studyTopicService.updateStudyTopic(id, topicDTO, userDetails.getId());
        return ResponseEntity.ok(updatedTopic);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteStudyTopic(@PathVariable Long id,
                                                            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        studyTopicService.deleteStudyTopic(id, userDetails.getId());
        return ResponseEntity.ok(new MessageResponse("Study topic deleted successfully!"));
    }

    @GetMapping("/subject/{subject}")
    public ResponseEntity<List<StudyTopicDTO>> getTopicsBySubject(@PathVariable String subject,
                                                                  @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<StudyTopicDTO> topics = studyTopicService.getTopicsBySubject(subject, userDetails.getId());
        return ResponseEntity.ok(topics);
    }

    @GetMapping("/completed")
    public ResponseEntity<List<StudyTopicDTO>> getCompletedTopics(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<StudyTopicDTO> topics = studyTopicService.getCompletedTopics(userDetails.getId());
        return ResponseEntity.ok(topics);
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<StudyTopicDTO>> getOverdueTopics(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<StudyTopicDTO> topics = studyTopicService.getOverdueTopics(userDetails.getId());
        return ResponseEntity.ok(topics);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<StudyTopicDTO> markAsComplete(@PathVariable Long id,
                                                        @AuthenticationPrincipal UserDetailsImpl userDetails) {
        StudyTopicDTO completedTopic = studyTopicService.markAsComplete(id, userDetails.getId());
        return ResponseEntity.ok(completedTopic);
    }
}