package com.example.enrollment.service.impl;

import com.example.enrollment.dto.EnrollmentViewDTO;
import com.example.enrollment.entity.Course;
import com.example.enrollment.entity.Enrollment;
import com.example.enrollment.entity.EnrollmentId;
import com.example.enrollment.repository.CourseRepository;
import com.example.enrollment.repository.EnrollmentRepository;
import com.example.enrollment.service.EnrollmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("^S\\d{6}$");
    private static final Pattern COURSE_ID_PATTERN = Pattern.compile("^C\\d{6}$");
    private static final String COURSE_TYPE_PUBLIC = "公共课";
    private static final String COURSE_TYPE_MAJOR = "专业课";
    private static final String COURSE_TYPE_ELECTIVE = "选修课";
    private static final int DEFAULT_CAPACITY = 50;

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentServiceImpl(CourseRepository courseRepository, EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentViewDTO> findAll() {
        return enrollmentRepository.findAllViewsOrderByStudentIdAndCourseId();
    }

    @Override
    @Transactional
    public List<EnrollmentViewDTO> importCsv(String csvText) {
        if (!StringUtils.hasText(csvText)) {
            return findAll();
        }

        LinkedHashMap<String, ParsedEnrollmentLine> uniqueEnrollmentMap = new LinkedHashMap<>();
        Map<String, ParsedEnrollmentLine> latestCourseMap = new LinkedHashMap<>();

        for (String rawLine : csvText.split("\\r?\\n")) {
            ParsedEnrollmentLine parsedLine = parseLine(rawLine);
            if (parsedLine == null) {
                continue;
            }

            uniqueEnrollmentMap.putIfAbsent(parsedLine.uniqueEnrollmentKey(), parsedLine);
            latestCourseMap.put(parsedLine.courseId(), parsedLine);
        }

        if (uniqueEnrollmentMap.isEmpty()) {
            return findAll();
        }

        Map<String, Course> courseMap = saveOrUpdateCourses(latestCourseMap.values());
        saveEnrollments(uniqueEnrollmentMap.values(), courseMap);

        List<EnrollmentViewDTO> result = findAll();
        printFormattedRecords(result);
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentViewDTO> search(String type, String keyword) {
        if (!StringUtils.hasText(type) || !StringUtils.hasText(keyword)) {
            return findAll();
        }

        return switch (type) {
            case "studentId" -> enrollmentRepository.searchByStudentId(keyword.trim());
            case "courseId" -> enrollmentRepository.searchByCourseId(keyword.trim());
            case "courseName" -> enrollmentRepository.searchByCourseName(keyword.trim());
            case "courseType" -> enrollmentRepository.searchByCourseType(keyword.trim());
            default -> throw new IllegalArgumentException("不支持的检索类型: " + type);
        };
    }

    private ParsedEnrollmentLine parseLine(String rawLine) {
        if (!StringUtils.hasText(rawLine)) {
            return null;
        }

        String[] parts = rawLine.split(",", -1);
        if (parts.length < 3) {
            return null;
        }

        String studentId = parts[0].trim();
        String courseId = parts[1].trim();
        String courseName = parts[2].trim();
        String courseType = parts.length >= 4 ? parts[3].trim() : "";

        if (!STUDENT_ID_PATTERN.matcher(studentId).matches()) {
            return null;
        }
        if (!COURSE_ID_PATTERN.matcher(courseId).matches()) {
            return null;
        }
        if (!StringUtils.hasText(courseName)) {
            return null;
        }

        return new ParsedEnrollmentLine(studentId, courseId, courseName, normalizeCourseType(courseType, courseName));
    }

    private String normalizeCourseType(String courseType, String courseName) {
        if (StringUtils.hasText(courseType)) {
            String normalized = courseType.trim();
            if (Objects.equals(normalized, COURSE_TYPE_PUBLIC)
                    || Objects.equals(normalized, COURSE_TYPE_MAJOR)
                    || Objects.equals(normalized, COURSE_TYPE_ELECTIVE)) {
                return normalized;
            }
        }
        return inferCourseType(courseName);
    }

    private String inferCourseType(String courseName) {
        String normalizedName = courseName.toLowerCase(Locale.ROOT);

        if (containsAny(normalizedName, "java", "程序", "算法", "数据库", "计算机", "网络")) {
            return COURSE_TYPE_MAJOR;
        }
        if (containsAny(normalizedName, "英语", "数学", "体育", "政治")) {
            return COURSE_TYPE_PUBLIC;
        }
        return COURSE_TYPE_ELECTIVE;
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private Map<String, Course> saveOrUpdateCourses(Collection<ParsedEnrollmentLine> courseDefinitions) {
        Set<String> courseIds = courseDefinitions.stream()
                .map(ParsedEnrollmentLine::courseId)
                .collect(Collectors.toSet());

        Map<String, Course> existingCourseMap = courseRepository.findAllById(courseIds).stream()
                .collect(Collectors.toMap(Course::getCourseId, course -> course));

        List<Course> coursesToSave = new ArrayList<>();

        for (ParsedEnrollmentLine line : courseDefinitions) {
            Course course = existingCourseMap.get(line.courseId());
            if (course == null) {
                course = new Course(line.courseId(), line.courseName(), line.courseType(), DEFAULT_CAPACITY);
                existingCourseMap.put(course.getCourseId(), course);
            } else {
                course.setCourseName(line.courseName());
                course.setCourseType(line.courseType());
                if (course.getCapacity() == null) {
                    course.setCapacity(DEFAULT_CAPACITY);
                }
            }
            coursesToSave.add(course);
        }

        courseRepository.saveAll(coursesToSave);
        return existingCourseMap;
    }

    private void saveEnrollments(Collection<ParsedEnrollmentLine> parsedLines, Map<String, Course> courseMap) {
        List<EnrollmentId> batchIds = parsedLines.stream()
                .map(line -> new EnrollmentId(line.studentId(), line.courseId()))
                .toList();

        Set<EnrollmentId> existingIds = enrollmentRepository.findAllById(batchIds).stream()
                .map(Enrollment::getId)
                .collect(Collectors.toSet());

        List<Enrollment> enrollmentsToSave = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (ParsedEnrollmentLine line : parsedLines) {
            EnrollmentId enrollmentId = new EnrollmentId(line.studentId(), line.courseId());
            if (existingIds.contains(enrollmentId)) {
                continue;
            }

            Course course = courseMap.get(line.courseId());
            enrollmentsToSave.add(new Enrollment(enrollmentId, course, now));
        }

        if (!enrollmentsToSave.isEmpty()) {
            enrollmentRepository.saveAll(enrollmentsToSave);
        }
    }

    private void printFormattedRecords(List<EnrollmentViewDTO> enrollments) {
        for (EnrollmentViewDTO enrollment : enrollments) {
            System.out.printf(
                    "学生ID：%s，课程ID：%s，课程名称：%s，课程类型：%s%n",
                    enrollment.getStudentId(),
                    enrollment.getCourseId(),
                    enrollment.getCourseName(),
                    enrollment.getCourseType()
            );
        }
    }

    private record ParsedEnrollmentLine(String studentId, String courseId, String courseName, String courseType) {
        private String uniqueEnrollmentKey() {
            return studentId + "|" + courseId;
        }
    }
}
