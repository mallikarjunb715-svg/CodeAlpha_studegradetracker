package com.grade.tracker.dto;

import java.util.List;
import java.util.Map;

public class StudentComparisonDto {
    private List<StudentDto> students;
    private List<String> subjects;
    private Long topperStudentId;
    private String topperName;
    private Double topperAverage;
    private Map<String, List<Double>> subjectComparisonMatrix; // SubjectName -> List of Marks corresponding to students

    public StudentComparisonDto() {}

    public List<StudentDto> getStudents() { return students; }
    public void setStudents(List<StudentDto> students) { this.students = students; }

    public List<String> getSubjects() { return subjects; }
    public void setSubjects(List<String> subjects) { this.subjects = subjects; }

    public Long getTopperStudentId() { return topperStudentId; }
    public void setTopperStudentId(Long topperStudentId) { this.topperStudentId = topperStudentId; }

    public String getTopperName() { return topperName; }
    public void setTopperName(String topperName) { this.topperName = topperName; }

    public Double getTopperAverage() { return topperAverage; }
    public void setTopperAverage(Double topperAverage) { this.topperAverage = topperAverage; }

    public Map<String, List<Double>> getSubjectComparisonMatrix() { return subjectComparisonMatrix; }
    public void setSubjectComparisonMatrix(Map<String, List<Double>> subjectComparisonMatrix) { this.subjectComparisonMatrix = subjectComparisonMatrix; }
}
