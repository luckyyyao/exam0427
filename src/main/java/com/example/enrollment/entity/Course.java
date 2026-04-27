package com.example.enrollment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(
        name = "courses",
        indexes = {
                @Index(name = "idx_courses_course_type", columnList = "course_type"),
                @Index(name = "idx_courses_course_name", columnList = "course_name")
        }
)
public class Course {

    @Id
    @Column(name = "course_id", length = 20, nullable = false)
    private String courseId;

    @Column(name = "course_name", length = 50, nullable = false)
    private String courseName;

    @Column(name = "course_type", length = 20, nullable = false)
    private String courseType;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    public Course() {
    }

    public Course(String courseId, String courseName, String courseType, Integer capacity) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseType = courseType;
        this.capacity = capacity;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseType() {
        return courseType;
    }

    public void setCourseType(String courseType) {
        this.courseType = courseType;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }
}
