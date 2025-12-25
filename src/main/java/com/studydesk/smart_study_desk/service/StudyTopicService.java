package com.studydesk.smart_study_desk.service;

import com.studydesk.smart_study_desk.dto.StudyTopicDTO;
import com.studydesk.smart_study_desk.entity.StudyTopic;
import com.studydesk.smart_study_desk.entity.User;
import com.studydesk.smart_study_desk.exception.ResourceNotFoundException;
import com.studydesk.smart_study_desk.repository.StudyTopicRepository;
import com.studydesk.smart_study_desk.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudyTopicService {

    private final StudyTopicRepository studyTopicRepository;
    private final UserRepository userRepository;

    @Transactional
    public StudyTopicDTO createStudyTopic(StudyTopicDTO topicDTO, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        StudyTopic topic = StudyTopic.builder()
                .name(topicDTO.getName())
                .description(topicDTO.getDescription())
                .subject(topicDTO.getSubject())
                .completionPercentage(topicDTO.getCompletionPercentage() != null ? topicDTO.getCompletionPercentage() : 0)
                .targetDate(topicDTO.getTargetDate())
                .isCompleted(topicDTO.getIsCompleted() != null ? topicDTO.getIsCompleted() : false)
                .user(user)
                .build();

        StudyTopic savedTopic = studyTopicRepository.save(topic);
        return convertToDTO(savedTopic);
    }

    public List<StudyTopicDTO> getAllTopicsByUser(Long userId) {
        return studyTopicRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public StudyTopicDTO getTopicById(Long id, Long userId) {
        StudyTopic topic = studyTopicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("StudyTopic", "id", id));

        if (!topic.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to access this topic");
        }

        return convertToDTO(topic);
    }

    @Transactional
    public StudyTopicDTO updateStudyTopic(Long id, StudyTopicDTO topicDTO, Long userId) {
        StudyTopic topic = studyTopicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("StudyTopic", "id", id));

        if (!topic.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to update this topic");
        }

        topic.setName(topicDTO.getName());
        topic.setDescription(topicDTO.getDescription());
        topic.setSubject(topicDTO.getSubject());

        if (topicDTO.getCompletionPercentage() != null) {
            topic.setCompletionPercentage(topicDTO.getCompletionPercentage());
            if (topicDTO.getCompletionPercentage() >= 100) {
                topic.setIsCompleted(true);
            }
        }

        topic.setTargetDate(topicDTO.getTargetDate());

        if (topicDTO.getIsCompleted() != null) {
            topic.setIsCompleted(topicDTO.getIsCompleted());
        }

        StudyTopic updatedTopic = studyTopicRepository.save(topic);
        return convertToDTO(updatedTopic);
    }

    @Transactional
    public void deleteStudyTopic(Long id, Long userId) {
        StudyTopic topic = studyTopicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("StudyTopic", "id", id));

        if (!topic.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to delete this topic");
        }

        studyTopicRepository.delete(topic);
    }

    public List<StudyTopicDTO> getTopicsBySubject(String subject, Long userId) {
        return studyTopicRepository.findByUserIdAndSubject(userId, subject).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<StudyTopicDTO> getCompletedTopics(Long userId) {
        return studyTopicRepository.findByUserIdAndIsCompleted(userId, true).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<StudyTopicDTO> getOverdueTopics(Long userId) {
        return studyTopicRepository.findOverdueTopics(userId, LocalDate.now()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public StudyTopicDTO markAsComplete(Long id, Long userId) {
        StudyTopic topic = studyTopicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("StudyTopic", "id", id));

        if (!topic.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to update this topic");
        }

        topic.markAsComplete();
        StudyTopic updatedTopic = studyTopicRepository.save(topic);
        return convertToDTO(updatedTopic);
    }

    private StudyTopicDTO convertToDTO(StudyTopic topic) {
        return StudyTopicDTO.builder()
                .id(topic.getId())
                .name(topic.getName())
                .description(topic.getDescription())
                .subject(topic.getSubject())
                .completionPercentage(topic.getCompletionPercentage())
                .targetDate(topic.getTargetDate())
                .isCompleted(topic.getIsCompleted())
                .createdAt(topic.getCreatedAt())
                .updatedAt(topic.getUpdatedAt())
                .build();
    }
}