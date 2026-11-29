package com.grade.tracker.dto;

import java.util.Map;
import java.util.List;

public class DashboardAnalyticsDto {
    private Long totalStudents;
    private Double classAverage;
    private Double highestScore;
    private Double lowestScore;
    private Double passPercentage;
    private Double failPercentage;
    private Long passedStudents;
    private Long failedStudents;

    private StudentSummaryDto topPerformer;
    private StudentSummaryDto lowestPerformer;

    private Map<String, Long> gradeDistribution;
    private List<SubjectAnalyticsDto> subjectAnalytics;

    public static class StudentSummaryDto {
        private Long id;
        private String studentId;
        private String name;
        private String department;
        private Double averagePercentage;
        private String grade;

        public StudentSummaryDto() {}
        public StudentSummaryDto(Long id, String studentId, String name, String department, Double averagePercentage, String grade) {
            this.id = id;
            this.studentId = studentId;
            this.name = name;
            this.department = department;
            this.averagePercentage = averagePercentage;
            this.grade = grade;
        }

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getStudentId() { return studentId; }
        public void setStudentId(String studentId) { this.studentId = studentId; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDepartment() { return department; }
        public void setDepartment(String department) { this.department = department; }
        public Double getAveragePercentage() { return averagePercentage; }
        public void setAveragePercentage(Double averagePercentage) { this.averagePercentage = averagePercentage; }
        public String getGrade() { return grade; }
        public void setGrade(String grade) { this.grade = grade; }
    }

    public static class SubjectAnalyticsDto {
        private Long subjectId;
        private String subjectName;
        private String subjectCode;
        private Double subjectAverage;
        private Double highestMark;
        private String highestScorerName;
        private Double lowestMark;
        private String lowestScorerName;

        public SubjectAnalyticsDto() {}

        public Long getSubjectId() { return subjectId; }
        public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }
        public String getSubjectName() { return subjectName; }
        public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
        public String getSubjectCode() { return subjectCode; }
        public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }
        public Double getSubjectAverage() { return subjectAverage; }
        public void setSubjectAverage(Double subjectAverage) { this.subjectAverage = subjectAverage; }
        public Double getHighestMark() { return highestMark; }
        public void setHighestMark(Double highestMark) { this.highestMark = highestMark; }
        public String getHighestScorerName() { return highestScorerName; }
        public void setHighestScorerName(String highestScorerName) { this.highestScorerName = highestScorerName; }
        public Double getLowestMark() { return lowestMark; }
        public void setLowestMark(Double lowestMark) { this.lowestMark = lowestMark; }
        public String getLowestScorerName() { return lowestScorerName; }
        public void setLowestScorerName(String lowestScorerName) { this.lowestScorerName = lowestScorerName; }
    }

    public DashboardAnalyticsDto() {}

    // Getters and Setters
    public Long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(Long totalStudents) { this.totalStudents = totalStudents; }
    public Double getClassAverage() { return classAverage; }
    public void setClassAverage(Double classAverage) { this.classAverage = classAverage; }
    public Double getHighestScore() { return highestScore; }
    public void setHighestScore(Double highestScore) { this.highestScore = highestScore; }
    public Double getLowestScore() { return lowestScore; }
    public void setLowestScore(Double lowestScore) { this.lowestScore = lowestScore; }
    public Double getPassPercentage() { return passPercentage; }
    public void setPassPercentage(Double passPercentage) { this.passPercentage = passPercentage; }
    public Double getFailPercentage() { return failPercentage; }
    public void setFailPercentage(Double failPercentage) { this.failPercentage = failPercentage; }
    public Long getPassedStudents() { return passedStudents; }
    public void setPassedStudents(Long passedStudents) { this.passedStudents = passedStudents; }
    public Long getFailedStudents() { return failedStudents; }
    public void setFailedStudents(Long failedStudents) { this.failedStudents = failedStudents; }
    public StudentSummaryDto getTopPerformer() { return topPerformer; }
    public void setTopPerformer(StudentSummaryDto topPerformer) { this.topPerformer = topPerformer; }
    public StudentSummaryDto getLowestPerformer() { return lowestPerformer; }
    public void setLowestPerformer(StudentSummaryDto lowestPerformer) { this.lowestPerformer = lowestPerformer; }
    public Map<String, Long> getGradeDistribution() { return gradeDistribution; }
    public void setGradeDistribution(Map<String, Long> gradeDistribution) { this.gradeDistribution = gradeDistribution; }
    public List<SubjectAnalyticsDto> getSubjectAnalytics() { return subjectAnalytics; }
    public void setSubjectAnalytics(List<SubjectAnalyticsDto> subjectAnalytics) { this.subjectAnalytics = subjectAnalytics; }
}
