package com.studydesk.smart_study_desk.service;

import com.studydesk.smart_study_desk.dto.FlashcardDTO;
import com.studydesk.smart_study_desk.entity.Flashcard;
import com.studydesk.smart_study_desk.entity.Note;
import com.studydesk.smart_study_desk.entity.User;
import com.studydesk.smart_study_desk.exception.ResourceNotFoundException;
import com.studydesk.smart_study_desk.repository.FlashcardRepository;
import com.studydesk.smart_study_desk.repository.NoteRepository;
import com.studydesk.smart_study_desk.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlashcardService {

    private final FlashcardRepository flashcardRepository;
    private final UserRepository userRepository;
    private final NoteRepository noteRepository;

    @Transactional
    public FlashcardDTO createFlashcard(FlashcardDTO flashcardDTO, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Flashcard flashcard = Flashcard.builder()
                .question(flashcardDTO.getQuestion())
                .answer(flashcardDTO.getAnswer())
                .subject(flashcardDTO.getSubject())
                .tags(flashcardDTO.getTags())
                .status(flashcardDTO.getStatus() != null ? flashcardDTO.getStatus() : Flashcard.FlashcardStatus.NEEDS_REVIEW)
                .reviewCount(0)
                .sourceNoteId(flashcardDTO.getSourceNoteId())
                .user(user)
                .build();

        Flashcard savedFlashcard = flashcardRepository.save(flashcard);
        return convertToDTO(savedFlashcard);
    }

    public List<FlashcardDTO> getAllFlashcardsByUser(Long userId) {
        return flashcardRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public FlashcardDTO getFlashcardById(Long id, Long userId) {
        Flashcard flashcard = flashcardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flashcard", "id", id));

        if (!flashcard.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to access this flashcard");
        }

        return convertToDTO(flashcard);
    }

    @Transactional
    public FlashcardDTO updateFlashcard(Long id, FlashcardDTO flashcardDTO, Long userId) {
        Flashcard flashcard = flashcardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flashcard", "id", id));

        if (!flashcard.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to update this flashcard");
        }

        flashcard.setQuestion(flashcardDTO.getQuestion());
        flashcard.setAnswer(flashcardDTO.getAnswer());
        flashcard.setSubject(flashcardDTO.getSubject());
        flashcard.setTags(flashcardDTO.getTags());
        if (flashcardDTO.getStatus() != null) {
            flashcard.setStatus(flashcardDTO.getStatus());
        }

        Flashcard updatedFlashcard = flashcardRepository.save(flashcard);
        return convertToDTO(updatedFlashcard);
    }

    @Transactional
    public void deleteFlashcard(Long id, Long userId) {
        Flashcard flashcard = flashcardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flashcard", "id", id));

        if (!flashcard.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to delete this flashcard");
        }

        flashcardRepository.delete(flashcard);
    }

    public List<FlashcardDTO> getFlashcardsBySubject(String subject, Long userId) {
        return flashcardRepository.findByUserIdAndSubject(userId, subject).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FlashcardDTO> getFlashcardsByStatus(Flashcard.FlashcardStatus status, Long userId) {
        return flashcardRepository.findByUserIdAndStatus(userId, status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public FlashcardDTO reviewFlashcard(Long id, Long userId) {
        Flashcard flashcard = flashcardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flashcard", "id", id));

        if (!flashcard.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to review this flashcard");
        }

        flashcard.incrementReviewCount();
        Flashcard updatedFlashcard = flashcardRepository.save(flashcard);
        return convertToDTO(updatedFlashcard);
    }

    public List<FlashcardDTO> searchFlashcards(String keyword, Long userId) {
        return flashcardRepository.searchFlashcards(userId, keyword).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<FlashcardDTO> generateFlashcardsFromNote(Long noteId, Long userId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new ResourceNotFoundException("Note", "id", noteId));

        if (!note.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to access this note");
        }

        List<Flashcard> generatedFlashcards = new ArrayList<>();
        String content = note.getContent();

        if (content != null && !content.isEmpty()) {
            String[] sentences = content.split("\\.");

            for (int i = 0; i < sentences.length - 1; i += 2) {
                if (sentences[i].trim().length() > 10 && i + 1 < sentences.length) {
                    Flashcard flashcard = Flashcard.builder()
                            .question("Q: " + sentences[i].trim() + "?")
                            .answer("A: " + sentences[i + 1].trim())
                            .subject(note.getSubject())
                            .tags(note.getTags())
                            .status(Flashcard.FlashcardStatus.NEEDS_REVIEW)
                            .reviewCount(0)
                            .sourceNoteId(noteId)
                            .user(note.getUser())
                            .build();

                    generatedFlashcards.add(flashcard);
                }
            }
        }

        if (!generatedFlashcards.isEmpty()) {
            List<Flashcard> savedFlashcards = flashcardRepository.saveAll(generatedFlashcards);
            return savedFlashcards.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    private FlashcardDTO convertToDTO(Flashcard flashcard) {
        return FlashcardDTO.builder()
                .id(flashcard.getId())
                .question(flashcard.getQuestion())
                .answer(flashcard.getAnswer())
                .subject(flashcard.getSubject())
                .tags(flashcard.getTags())
                .status(flashcard.getStatus())
                .reviewCount(flashcard.getReviewCount())
                .sourceNoteId(flashcard.getSourceNoteId())
                .createdAt(flashcard.getCreatedAt())
                .updatedAt(flashcard.getUpdatedAt())
                .build();
    }
}