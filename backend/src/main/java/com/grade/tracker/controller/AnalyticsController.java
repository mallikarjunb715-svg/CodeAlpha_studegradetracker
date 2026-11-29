package com.grade.tracker.controller;

import com.grade.tracker.dto.DashboardAnalyticsDto;
import com.grade.tracker.dto.StudentComparisonDto;
import com.grade.tracker.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping
    public ResponseEntity<DashboardAnalyticsDto> getDashboardAnalytics() {
        return ResponseEntity.ok(analyticsService.getDashboardAnalytics());
    }

    @GetMapping("/comparison")
    public ResponseEntity<StudentComparisonDto> compareStudents(
            @RequestParam(value = "studentIds", required = false) String studentIdsParam) {
        if (studentIdsParam == null || studentIdsParam.trim().isEmpty()) {
            return ResponseEntity.ok(analyticsService.compareStudents(Collections.emptyList()));
        }

        List<Long> ids = Arrays.stream(studentIdsParam.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toList());

        return ResponseEntity.ok(analyticsService.compareStudents(ids));
    }
}
