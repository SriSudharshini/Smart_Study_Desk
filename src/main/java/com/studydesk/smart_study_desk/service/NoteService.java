package com.studydesk.smart_study_desk.service;

import com.studydesk.smart_study_desk.dto.NoteDTO;
import com.studydesk.smart_study_desk.entity.Note;
import com.studydesk.smart_study_desk.entity.User;
import com.studydesk.smart_study_desk.exception.ResourceNotFoundException;
import com.studydesk.smart_study_desk.repository.NoteRepository;
import com.studydesk.smart_study_desk.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    @Transactional
    public NoteDTO createNote(NoteDTO noteDTO, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Note note = Note.builder()
                .title(noteDTO.getTitle())
                .content(noteDTO.getContent())
                .subject(noteDTO.getSubject())
                .tags(noteDTO.getTags())
                .isFavorite(noteDTO.getIsFavorite() != null ? noteDTO.getIsFavorite() : false)
                .user(user)
                .build();

        Note savedNote = noteRepository.save(note);
        return convertToDTO(savedNote);
    }

    public List<NoteDTO> getAllNotesByUser(Long userId) {
        return noteRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public NoteDTO getNoteById(Long id, Long userId) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note", "id", id));

        if (!note.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to access this note");
        }

        return convertToDTO(note);
    }

    @Transactional
    public NoteDTO updateNote(Long id, NoteDTO noteDTO, Long userId) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note", "id", id));

        if (!note.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to update this note");
        }

        note.setTitle(noteDTO.getTitle());
        note.setContent(noteDTO.getContent());
        note.setSubject(noteDTO.getSubject());
        note.setTags(noteDTO.getTags());
        if (noteDTO.getIsFavorite() != null) {
            note.setIsFavorite(noteDTO.getIsFavorite());
        }

        Note updatedNote = noteRepository.save(note);
        return convertToDTO(updatedNote);
    }

    @Transactional
    public void deleteNote(Long id, Long userId) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Note", "id", id));

        if (!note.getUser().getId().equals(userId)) {
            throw new RuntimeException("You don't have permission to delete this note");
        }

        noteRepository.delete(note);
    }

    public List<NoteDTO> getNotesBySubject(String subject, Long userId) {
        return noteRepository.findByUserIdAndSubject(userId, subject).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<NoteDTO> getFavoriteNotes(Long userId) {
        return noteRepository.findByUserIdAndIsFavorite(userId, true).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<NoteDTO> searchNotes(String keyword, Long userId) {
        return noteRepository.searchNotes(userId, keyword).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<String> getAllSubjects(Long userId) {
        return noteRepository.findDistinctSubjectsByUserId(userId);
    }

    private NoteDTO convertToDTO(Note note) {
        return NoteDTO.builder()
                .id(note.getId())
                .title(note.getTitle())
                .content(note.getContent())
                .subject(note.getSubject())
                .tags(note.getTags())
                .isFavorite(note.getIsFavorite())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
}