package com.grade.tracker.controller;

import com.grade.tracker.dto.MarkDto;
import com.grade.tracker.dto.MarkRequestDto;
import com.grade.tracker.service.MarksService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/marks")
@CrossOrigin(origins = "*")
public class MarksController {

    @Autowired
    private MarksService marksService;

    @GetMapping("/{studentId}")
    public ResponseEntity<List<MarkDto>> getMarksByStudentId(@PathVariable Long studentId) {
        return ResponseEntity.ok(marksService.getMarksByStudentId(studentId));
    }

    @PostMapping
    public ResponseEntity<List<MarkDto>> addOrUpdateMarks(@Valid @RequestBody MarkRequestDto requestDto) {
        List<MarkDto> saved = marksService.saveOrUpdateMarks(requestDto);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{markId}")
    public ResponseEntity<Map<String, String>> deleteMark(@PathVariable Long markId) {
        marksService.deleteMark(markId);
        return ResponseEntity.ok(Map.of("message", "Mark record removed successfully"));
    }
}
