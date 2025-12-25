package com.studydesk.smart_study_desk.controller;

import com.studydesk.smart_study_desk.dto.MessageResponse;
import com.studydesk.smart_study_desk.dto.NoteDTO;
import com.studydesk.smart_study_desk.security.UserDetailsImpl;
import com.studydesk.smart_study_desk.service.NoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    public ResponseEntity<NoteDTO> createNote(@Valid @RequestBody NoteDTO noteDTO,
                                              @AuthenticationPrincipal UserDetailsImpl userDetails) {
        NoteDTO createdNote = noteService.createNote(noteDTO, userDetails.getId());
        return new ResponseEntity<>(createdNote, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<NoteDTO>> getAllNotes(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<NoteDTO> notes = noteService.getAllNotesByUser(userDetails.getId());
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteDTO> getNoteById(@PathVariable Long id,
                                               @AuthenticationPrincipal UserDetailsImpl userDetails) {
        NoteDTO note = noteService.getNoteById(id, userDetails.getId());
        return ResponseEntity.ok(note);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteDTO> updateNote(@PathVariable Long id,
                                              @Valid @RequestBody NoteDTO noteDTO,
                                              @AuthenticationPrincipal UserDetailsImpl userDetails) {
        NoteDTO updatedNote = noteService.updateNote(id, noteDTO, userDetails.getId());
        return ResponseEntity.ok(updatedNote);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteNote(@PathVariable Long id,
                                                      @AuthenticationPrincipal UserDetailsImpl userDetails) {
        noteService.deleteNote(id, userDetails.getId());
        return ResponseEntity.ok(new MessageResponse("Note deleted successfully!"));
    }

    @GetMapping("/subject/{subject}")
    public ResponseEntity<List<NoteDTO>> getNotesBySubject(@PathVariable String subject,
                                                           @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<NoteDTO> notes = noteService.getNotesBySubject(subject, userDetails.getId());
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/favorites")
    public ResponseEntity<List<NoteDTO>> getFavoriteNotes(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<NoteDTO> notes = noteService.getFavoriteNotes(userDetails.getId());
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/search")
    public ResponseEntity<List<NoteDTO>> searchNotes(@RequestParam String keyword,
                                                     @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<NoteDTO> notes = noteService.searchNotes(keyword, userDetails.getId());
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/subjects")
    public ResponseEntity<List<String>> getAllSubjects(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<String> subjects = noteService.getAllSubjects(userDetails.getId());
        return ResponseEntity.ok(subjects);
    }
}