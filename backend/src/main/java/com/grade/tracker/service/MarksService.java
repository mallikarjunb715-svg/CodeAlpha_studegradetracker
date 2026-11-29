package com.grade.tracker.service;

import com.grade.tracker.dto.MarkDto;
import com.grade.tracker.dto.MarkRequestDto;
import com.grade.tracker.entity.Mark;
import com.grade.tracker.entity.Student;
import com.grade.tracker.entity.Subject;
import com.grade.tracker.exception.InvalidDataException;
import com.grade.tracker.exception.ResourceNotFoundException;
import com.grade.tracker.repository.MarkRepository;
import com.grade.tracker.repository.StudentRepository;
import com.grade.tracker.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class MarksService {

    @Autowired
    private MarkRepository markRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    public List<MarkDto> getMarksByStudentId(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + studentId));

        List<Mark> marks = markRepository.findByStudentId(studentId);
        List<MarkDto> dtos = new ArrayList<>();

        for (Mark m : marks) {
            MarkDto dto = new MarkDto();
            dto.setId(m.getId());
            dto.setStudentId(student.getId());
            dto.setStudentName(student.getName());
            dto.setSubjectId(m.getSubject().getId());
            dto.setSubjectName(m.getSubject().getSubjectName());
            dto.setSubjectCode(m.getSubject().getSubjectCode());
            dto.setMarksObtained(m.getMarksObtained());
            dto.setMaximumMarks(m.getMaximumMarks());

            double pct = (m.getMarksObtained() / m.getMaximumMarks()) * 100.0;
            dto.setPercentage(Math.round(pct * 10.0) / 10.0);
            dto.setGrade(StudentService.calculateGrade(pct));
            dtos.add(dto);
        }

        return dtos;
    }

    @Transactional
    public List<MarkDto> saveOrUpdateMarks(MarkRequestDto requestDto) {
        Student student = studentRepository.findById(requestDto.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + requestDto.getStudentId()));

        if (requestDto.getSubjectMarks() == null || requestDto.getSubjectMarks().isEmpty()) {
            throw new InvalidDataException("Subject marks list cannot be empty.");
        }

        List<Mark> savedMarks = new ArrayList<>();

        for (MarkRequestDto.SubjectMarkEntry entry : requestDto.getSubjectMarks()) {
            if (entry.getMarksObtained() < 0.0 || entry.getMarksObtained() > 100.0) {
                throw new InvalidDataException("Marks must be between 0.0 and 100.0. Received: " + entry.getMarksObtained());
            }

            Subject subject = subjectRepository.findById(entry.getSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subject not found with ID: " + entry.getSubjectId()));

            Optional<Mark> existingOpt = markRepository.findByStudentIdAndSubjectId(student.getId(), subject.getId());

            Mark mark;
            if (existingOpt.isPresent()) {
                mark = existingOpt.get();
                mark.setMarksObtained(entry.getMarksObtained());
                mark.setMaximumMarks(entry.getMaximumMarks() != null ? entry.getMaximumMarks() : 100.0);
            } else {
                mark = new Mark(student, subject, entry.getMarksObtained(), entry.getMaximumMarks());
            }

            savedMarks.add(markRepository.save(mark));
        }

        return getMarksByStudentId(student.getId());
    }

    @Transactional
    public void deleteMark(Long markId) {
        if (!markRepository.existsById(markId)) {
            throw new ResourceNotFoundException("Mark record not found with ID: " + markId);
        }
        markRepository.deleteById(markId);
    }
}
