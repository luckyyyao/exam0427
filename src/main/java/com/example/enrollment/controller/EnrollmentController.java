package com.example.enrollment.controller;

import com.example.enrollment.dto.CsvImportRequest;
import com.example.enrollment.dto.EnrollmentViewDTO;
import com.example.enrollment.service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

@Controller
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/api/enrollments")
    @ResponseBody
    public List<EnrollmentViewDTO> findAll() {
        return enrollmentService.findAll();
    }

    @PostMapping("/api/enrollments/import")
    @ResponseBody
    public List<EnrollmentViewDTO> importCsv(@RequestBody CsvImportRequest request) {
        String csvText = request == null ? null : request.getCsvText();
        return enrollmentService.importCsv(csvText);
    }

    @GetMapping("/api/enrollments/search")
    @ResponseBody
    public List<EnrollmentViewDTO> search(@RequestParam String type, @RequestParam String keyword) {
        return enrollmentService.search(type, keyword);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseBody
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", ex.getMessage()));
    }
}
