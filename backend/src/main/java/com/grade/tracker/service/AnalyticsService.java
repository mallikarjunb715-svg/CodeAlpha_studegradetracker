package com.grade.tracker.service;

import com.grade.tracker.dto.DashboardAnalyticsDto;
import com.grade.tracker.dto.MarkDto;
import com.grade.tracker.dto.StudentComparisonDto;
import com.grade.tracker.dto.StudentDto;
import com.grade.tracker.entity.Mark;
import com.grade.tracker.entity.Subject;
import com.grade.tracker.repository.MarkRepository;
import com.grade.tracker.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private StudentService studentService;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private MarkRepository markRepository;

    public DashboardAnalyticsDto getDashboardAnalytics() {
        List<StudentDto> students = studentService.getAllStudents();
        DashboardAnalyticsDto analytics = new DashboardAnalyticsDto();

        if (students.isEmpty()) {
            analytics.setTotalStudents(0L);
            analytics.setClassAverage(0.0);
            analytics.setHighestScore(0.0);
            analytics.setLowestScore(0.0);
            analytics.setPassPercentage(0.0);
            analytics.setFailPercentage(0.0);
            analytics.setPassedStudents(0L);
            analytics.setFailedStudents(0L);
            analytics.setGradeDistribution(createEmptyGradeDistribution());
            analytics.setSubjectAnalytics(new ArrayList<>());
            return analytics;
        }

        analytics.setTotalStudents((long) students.size());

        double totalAvgSum = 0.0;
        double maxScore = -1.0;
        double minScore = 101.0;
        long passCount = 0;
        long failCount = 0;

        StudentDto topStudent = null;
        StudentDto bottomStudent = null;

        Map<String, Long> gradeDist = createEmptyGradeDistribution();

        for (StudentDto s : students) {
            double avg = s.getAveragePercentage() != null ? s.getAveragePercentage() : 0.0;
            totalAvgSum += avg;

            if (avg > maxScore) {
                maxScore = avg;
                topStudent = s;
            }
            if (avg < minScore && s.getTotalSubjects() > 0) {
                minScore = avg;
                bottomStudent = s;
            }

            if ("PASS".equalsIgnoreCase(s.getStatus())) {
                passCount++;
            } else if ("FAIL".equalsIgnoreCase(s.getStatus())) {
                failCount++;
            }

            String grade = s.getGrade();
            if (grade != null && gradeDist.containsKey(grade)) {
                gradeDist.put(grade, gradeDist.get(grade) + 1);
            }
        }

        double classAvg = totalAvgSum / students.size();
        analytics.setClassAverage(Math.round(classAvg * 100.0) / 100.0);
        analytics.setHighestScore(maxScore >= 0.0 ? Math.round(maxScore * 10.0) / 10.0 : 0.0);
        analytics.setLowestScore(minScore <= 100.0 ? Math.round(minScore * 10.0) / 10.0 : 0.0);

        analytics.setPassedStudents(passCount);
        analytics.setFailedStudents(failCount);

        double passPct = ((double) passCount / students.size()) * 100.0;
        double failPct = ((double) failCount / students.size()) * 100.0;
        analytics.setPassPercentage(Math.round(passPct * 10.0) / 10.0);
        analytics.setFailPercentage(Math.round(failPct * 10.0) / 10.0);

        if (topStudent != null) {
            analytics.setTopPerformer(new DashboardAnalyticsDto.StudentSummaryDto(
                    topStudent.getId(),
                    topStudent.getStudentId(),
                    topStudent.getName(),
                    topStudent.getDepartment(),
                    topStudent.getAveragePercentage(),
                    topStudent.getGrade()
            ));
        }

        if (bottomStudent != null) {
            analytics.setLowestPerformer(new DashboardAnalyticsDto.StudentSummaryDto(
                    bottomStudent.getId(),
                    bottomStudent.getStudentId(),
                    bottomStudent.getName(),
                    bottomStudent.getDepartment(),
                    bottomStudent.getAveragePercentage(),
                    bottomStudent.getGrade()
            ));
        }

        analytics.setGradeDistribution(gradeDist);
        analytics.setSubjectAnalytics(calculateSubjectAnalytics());

        return analytics;
    }

    public StudentComparisonDto compareStudents(List<Long> studentIds) {
        StudentComparisonDto comparison = new StudentComparisonDto();

        if (studentIds == null || studentIds.isEmpty()) {
            comparison.setStudents(new ArrayList<>());
            comparison.setSubjects(new ArrayList<>());
            comparison.setSubjectComparisonMatrix(new HashMap<>());
            return comparison;
        }

        List<StudentDto> studentDtos = studentIds.stream()
                .map(id -> studentService.getStudentById(id))
                .collect(Collectors.toList());

        comparison.setStudents(studentDtos);

        List<Subject> subjects = subjectRepository.findAll();
        List<String> subjectNames = subjects.stream().map(Subject::getSubjectName).collect(Collectors.toList());
        comparison.setSubjects(subjectNames);

        // Subject comparison matrix: Subject -> [markStudent1, markStudent2, ...]
        Map<String, List<Double>> matrix = new LinkedHashMap<>();

        for (Subject subject : subjects) {
            List<Double> marksList = new ArrayList<>();
            for (StudentDto s : studentDtos) {
                double markValue = 0.0;
                if (s.getMarks() != null) {
                    for (MarkDto m : s.getMarks()) {
                        if (m.getSubjectId().equals(subject.getId())) {
                            markValue = m.getMarksObtained();
                            break;
                        }
                    }
                }
                marksList.add(markValue);
            }
            matrix.put(subject.getSubjectName(), marksList);
        }

        comparison.setSubjectComparisonMatrix(matrix);

        // Determine topper among selected students
        StudentDto topper = null;
        for (StudentDto s : studentDtos) {
            if (topper == null || (s.getAveragePercentage() != null && s.getAveragePercentage() > topper.getAveragePercentage())) {
                topper = s;
            }
        }

        if (topper != null) {
            comparison.setTopperStudentId(topper.getId());
            comparison.setTopperName(topper.getName());
            comparison.setTopperAverage(topper.getAveragePercentage());
        }

        return comparison;
    }

    private List<DashboardAnalyticsDto.SubjectAnalyticsDto> calculateSubjectAnalytics() {
        List<Subject> subjects = subjectRepository.findAll();
        List<DashboardAnalyticsDto.SubjectAnalyticsDto> list = new ArrayList<>();

        for (Subject sub : subjects) {
            List<Mark> marks = markRepository.findBySubjectId(sub.getId());
            DashboardAnalyticsDto.SubjectAnalyticsDto dto = new DashboardAnalyticsDto.SubjectAnalyticsDto();
            dto.setSubjectId(sub.getId());
            dto.setSubjectName(sub.getSubjectName());
            dto.setSubjectCode(sub.getSubjectCode());

            if (marks.isEmpty()) {
                dto.setSubjectAverage(0.0);
                dto.setHighestMark(0.0);
                dto.setHighestScorerName("N/A");
                dto.setLowestMark(0.0);
                dto.setLowestScorerName("N/A");
            } else {
                double total = 0.0;
                double max = -1.0;
                double min = 101.0;
                String topScorer = "";
                String lowScorer = "";

                for (Mark m : marks) {
                    total += m.getMarksObtained();
                    if (m.getMarksObtained() > max) {
                        max = m.getMarksObtained();
                        topScorer = m.getStudent().getName();
                    }
                    if (m.getMarksObtained() < min) {
                        min = m.getMarksObtained();
                        lowScorer = m.getStudent().getName();
                    }
                }

                dto.setSubjectAverage(Math.round((total / marks.size()) * 10.0) / 10.0);
                dto.setHighestMark(max);
                dto.setHighestScorerName(topScorer);
                dto.setLowestMark(min);
                dto.setLowestScorerName(lowScorer);
            }

            list.add(dto);
        }

        return list;
    }

    private Map<String, Long> createEmptyGradeDistribution() {
        Map<String, Long> map = new LinkedHashMap<>();
        map.put("A+", 0L);
        map.put("A", 0L);
        map.put("B", 0L);
        map.put("C", 0L);
        map.put("D", 0L);
        map.put("F", 0L);
        return map;
    }
}
