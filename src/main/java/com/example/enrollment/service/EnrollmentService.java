package com.example.enrollment.service;

import com.example.enrollment.dto.EnrollmentViewDTO;

import java.util.List;

public interface EnrollmentService {

    List<EnrollmentViewDTO> findAll();

    List<EnrollmentViewDTO> importCsv(String csvText);

    List<EnrollmentViewDTO> search(String type, String keyword);
}
