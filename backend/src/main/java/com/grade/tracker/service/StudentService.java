package com.grade.tracker.service;

import com.grade.tracker.dto.MarkDto;
import com.grade.tracker.dto.StudentDto;
import com.grade.tracker.entity.Mark;
import com.grade.tracker.entity.Student;
import com.grade.tracker.exception.DuplicateResourceException;
import com.grade.tracker.exception.ResourceNotFoundException;
import com.grade.tracker.repository.MarkRepository;
import com.grade.tracker.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private MarkRepository markRepository;

    public List<StudentDto> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public StudentDto getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));
        return convertToDto(student);
    }

    public StudentDto getStudentByStudentId(String studentId) {
        Student student = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with Student ID: " + studentId));
        return convertToDto(student);
    }

    public List<StudentDto> searchStudents(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllStudents();
        }
        return studentRepository.searchStudents(query.trim()).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public StudentDto createStudent(StudentDto dto) {
        if (studentRepository.existsByStudentId(dto.getStudentId())) {
            throw new DuplicateResourceException("Student ID '" + dto.getStudentId() + "' is already registered.");
        }
        if (studentRepository.existsByEmail(dto.getEmail())) {
            throw new DuplicateResourceException("Email '" + dto.getEmail() + "' is already registered.");
        }

        Student student = new Student(
                dto.getStudentId().trim(),
                dto.getName().trim(),
                dto.getEmail().trim(),
                dto.getDepartment().trim(),
                dto.getSemester(),
                dto.getPhone().trim()
        );

        Student saved = studentRepository.save(student);
        return convertToDto(saved);
    }

    @Transactional
    public StudentDto updateStudent(Long id, StudentDto dto) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + id));

        // Check duplicate studentId if changed
        if (!student.getStudentId().equalsIgnoreCase(dto.getStudentId().trim()) &&
                studentRepository.existsByStudentId(dto.getStudentId().trim())) {
            throw new DuplicateResourceException("Student ID '" + dto.getStudentId() + "' already belongs to another student.");
        }

        // Check duplicate email if changed
        if (!student.getEmail().equalsIgnoreCase(dto.getEmail().trim()) &&
                studentRepository.existsByEmail(dto.getEmail().trim())) {
            throw new DuplicateResourceException("Email '" + dto.getEmail() + "' is already used by another student.");
        }

        student.setStudentId(dto.getStudentId().trim());
        student.setName(dto.getName().trim());
        student.setEmail(dto.getEmail().trim());
        student.setDepartment(dto.getDepartment().trim());
        student.setSemester(dto.getSemester());
        student.setPhone(dto.getPhone().trim());

        Student updated = studentRepository.save(student);
        return convertToDto(updated);
    }

    @Transactional
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Student not found with ID: " + id);
        }
        studentRepository.deleteById(id);
    }

    public StudentDto convertToDto(Student student) {
        StudentDto dto = new StudentDto();
        dto.setId(student.getId());
        dto.setStudentId(student.getStudentId());
        dto.setName(student.getName());
        dto.setEmail(student.getEmail());
        dto.setDepartment(student.getDepartment());
        dto.setSemester(student.getSemester());
        dto.setPhone(student.getPhone());

        List<Mark> marks = markRepository.findByStudentId(student.getId());
        List<MarkDto> markDtos = new ArrayList<>();
        double totalObtained = 0.0;
        double totalMax = 0.0;
        boolean hasBacklog = false;

        for (Mark m : marks) {
            MarkDto mDto = new MarkDto();
            mDto.setId(m.getId());
            mDto.setStudentId(student.getId());
            mDto.setStudentName(student.getName());
            mDto.setSubjectId(m.getSubject().getId());
            mDto.setSubjectName(m.getSubject().getSubjectName());
            mDto.setSubjectCode(m.getSubject().getSubjectCode());
            mDto.setMarksObtained(m.getMarksObtained());
            mDto.setMaximumMarks(m.getMaximumMarks());

            double pct = (m.getMarksObtained() / m.getMaximumMarks()) * 100.0;
            mDto.setPercentage(Math.round(pct * 10.0) / 10.0);
            mDto.setGrade(calculateGrade(pct));

            if (pct < 40.0) {
                hasBacklog = true;
            }

            totalObtained += m.getMarksObtained();
            totalMax += m.getMaximumMarks();
            markDtos.add(mDto);
        }

        dto.setMarks(markDtos);
        dto.setTotalSubjects(markDtos.size());
        dto.setTotalMarks(Math.round(totalObtained * 10.0) / 10.0);
        dto.setMaxMarks(totalMax);

        if (!markDtos.isEmpty()) {
            double avg = (totalObtained / totalMax) * 100.0;
            dto.setAveragePercentage(Math.round(avg * 100.0) / 100.0);
            dto.setGrade(calculateGrade(avg));
            dto.setStatus((avg >= 50.0 && !hasBacklog) ? "PASS" : "FAIL");
        } else {
            dto.setAveragePercentage(0.0);
            dto.setGrade("N/A");
            dto.setStatus("PENDING");
        }

        return dto;
    }

    public static String calculateGrade(double percentage) {
        if (percentage >= 90.0) return "A+";
        if (percentage >= 80.0) return "A";
        if (percentage >= 70.0) return "B";
        if (percentage >= 60.0) return "C";
        if (percentage >= 50.0) return "D";
        return "F";
    }
}
