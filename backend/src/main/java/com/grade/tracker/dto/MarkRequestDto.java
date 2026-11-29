package com.grade.tracker.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class MarkRequestDto {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    private List<SubjectMarkEntry> subjectMarks;

    public static class SubjectMarkEntry {
        @NotNull(message = "Subject ID is required")
        private Long subjectId;

        @NotNull(message = "Marks obtained is required")
        @DecimalMin(value = "0.0", message = "Marks cannot be less than 0")
        @DecimalMax(value = "100.0", message = "Marks cannot exceed 100")
        private Double marksObtained;

        private Double maximumMarks = 100.0;

        public SubjectMarkEntry() {}

        public SubjectMarkEntry(Long subjectId, Double marksObtained, Double maximumMarks) {
            this.subjectId = subjectId;
            this.marksObtained = marksObtained;
            this.maximumMarks = (maximumMarks != null) ? maximumMarks : 100.0;
        }

        public Long getSubjectId() { return subjectId; }
        public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

        public Double getMarksObtained() { return marksObtained; }
        public void setMarksObtained(Double marksObtained) { this.marksObtained = marksObtained; }

        public Double getMaximumMarks() { return maximumMarks; }
        public void setMaximumMarks(Double maximumMarks) { this.maximumMarks = maximumMarks; }
    }

    public MarkRequestDto() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public List<SubjectMarkEntry> getSubjectMarks() { return subjectMarks; }
    public void setSubjectMarks(List<SubjectMarkEntry> subjectMarks) { this.subjectMarks = subjectMarks; }
}
