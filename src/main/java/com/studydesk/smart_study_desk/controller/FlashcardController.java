package com.studydesk.smart_study_desk.controller;

import com.studydesk.smart_study_desk.dto.FlashcardDTO;
import com.studydesk.smart_study_desk.dto.MessageResponse;
import com.studydesk.smart_study_desk.entity.Flashcard;
import com.studydesk.smart_study_desk.security.UserDetailsImpl;
import com.studydesk.smart_study_desk.service.FlashcardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flashcards")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class FlashcardController {

    private final FlashcardService flashcardService;

    @PostMapping
    public ResponseEntity<FlashcardDTO> createFlashcard(@Valid @RequestBody FlashcardDTO flashcardDTO,
                                                        @AuthenticationPrincipal UserDetailsImpl userDetails) {
        FlashcardDTO createdFlashcard = flashcardService.createFlashcard(flashcardDTO, userDetails.getId());
        return new ResponseEntity<>(createdFlashcard, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<FlashcardDTO>> getAllFlashcards(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<FlashcardDTO> flashcards = flashcardService.getAllFlashcardsByUser(userDetails.getId());
        return ResponseEntity.ok(flashcards);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlashcardDTO> getFlashcardById(@PathVariable Long id,
                                                         @AuthenticationPrincipal UserDetailsImpl userDetails) {
        FlashcardDTO flashcard = flashcardService.getFlashcardById(id, userDetails.getId());
        return ResponseEntity.ok(flashcard);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FlashcardDTO> updateFlashcard(@PathVariable Long id,
                                                        @Valid @RequestBody FlashcardDTO flashcardDTO,
                                                        @AuthenticationPrincipal UserDetailsImpl userDetails) {
        FlashcardDTO updatedFlashcard = flashcardService.updateFlashcard(id, flashcardDTO, userDetails.getId());
        return ResponseEntity.ok(updatedFlashcard);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteFlashcard(@PathVariable Long id,
                                                           @AuthenticationPrincipal UserDetailsImpl userDetails) {
        flashcardService.deleteFlashcard(id, userDetails.getId());
        return ResponseEntity.ok(new MessageResponse("Flashcard deleted successfully!"));
    }

    @GetMapping("/subject/{subject}")
    public ResponseEntity<List<FlashcardDTO>> getFlashcardsBySubject(@PathVariable String subject,
                                                                     @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<FlashcardDTO> flashcards = flashcardService.getFlashcardsBySubject(subject, userDetails.getId());
        return ResponseEntity.ok(flashcards);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<FlashcardDTO>> getFlashcardsByStatus(@PathVariable Flashcard.FlashcardStatus status,
                                                                    @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<FlashcardDTO> flashcards = flashcardService.getFlashcardsByStatus(status, userDetails.getId());
        return ResponseEntity.ok(flashcards);
    }

    @PostMapping("/{id}/review")
    public ResponseEntity<FlashcardDTO> reviewFlashcard(@PathVariable Long id,
                                                        @AuthenticationPrincipal UserDetailsImpl userDetails) {
        FlashcardDTO reviewedFlashcard = flashcardService.reviewFlashcard(id, userDetails.getId());
        return ResponseEntity.ok(reviewedFlashcard);
    }

    @GetMapping("/search")
    public ResponseEntity<List<FlashcardDTO>> searchFlashcards(@RequestParam String keyword,
                                                               @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<FlashcardDTO> flashcards = flashcardService.searchFlashcards(keyword, userDetails.getId());
        return ResponseEntity.ok(flashcards);
    }

    @PostMapping("/generate/{noteId}")
    public ResponseEntity<List<FlashcardDTO>> generateFlashcardsFromNote(@PathVariable Long noteId,
                                                                         @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<FlashcardDTO> generatedFlashcards = flashcardService.generateFlashcardsFromNote(noteId, userDetails.getId());
        return ResponseEntity.ok(generatedFlashcards);
    }
}