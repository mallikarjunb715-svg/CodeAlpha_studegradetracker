package com.grade.tracker.controller;

import com.grade.tracker.dto.SubjectDto;
import com.grade.tracker.entity.Subject;
import com.grade.tracker.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/subjects")
@CrossOrigin(origins = "*")
public class SubjectController {

    @Autowired
    private SubjectRepository subjectRepository;

    @GetMapping
    public ResponseEntity<List<SubjectDto>> getAllSubjects() {
        List<SubjectDto> dtos = subjectRepository.findAll().stream()
                .map(s -> new SubjectDto(s.getId(), s.getSubjectName(), s.getSubjectCode()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<SubjectDto> createSubject(@RequestBody SubjectDto dto) {
        Subject subject = new Subject(dto.getSubjectName(), dto.getSubjectCode());
        Subject saved = subjectRepository.save(subject);
        return new ResponseEntity<>(new SubjectDto(saved.getId(), saved.getSubjectName(), saved.getSubjectCode()), HttpStatus.CREATED);
    }
}
