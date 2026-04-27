package com.example.enrollment.repository;

import com.example.enrollment.dto.EnrollmentViewDTO;
import com.example.enrollment.entity.Enrollment;
import com.example.enrollment.entity.EnrollmentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, EnrollmentId> {

    @Query("""
            select new com.example.enrollment.dto.EnrollmentViewDTO(
                e.id.studentId,
                e.id.courseId,
                c.courseName,
                c.courseType,
                e.enrollTime
            )
            from Enrollment e
            join e.course c
            order by e.id.studentId asc, e.id.courseId asc
            """)
    List<EnrollmentViewDTO> findAllViewsOrderByStudentIdAndCourseId();

    @Query("""
            select new com.example.enrollment.dto.EnrollmentViewDTO(
                e.id.studentId,
                e.id.courseId,
                c.courseName,
                c.courseType,
                e.enrollTime
            )
            from Enrollment e
            join e.course c
            where e.id.studentId like concat('%', :keyword, '%')
            order by e.id.studentId asc, e.id.courseId asc
            """)
    List<EnrollmentViewDTO> searchByStudentId(@Param("keyword") String keyword);

    @Query("""
            select new com.example.enrollment.dto.EnrollmentViewDTO(
                e.id.studentId,
                e.id.courseId,
                c.courseName,
                c.courseType,
                e.enrollTime
            )
            from Enrollment e
            join e.course c
            where e.id.courseId like concat('%', :keyword, '%')
            order by e.id.studentId asc, e.id.courseId asc
            """)
    List<EnrollmentViewDTO> searchByCourseId(@Param("keyword") String keyword);

    @Query("""
            select new com.example.enrollment.dto.EnrollmentViewDTO(
                e.id.studentId,
                e.id.courseId,
                c.courseName,
                c.courseType,
                e.enrollTime
            )
            from Enrollment e
            join e.course c
            where lower(c.courseName) like lower(concat('%', :keyword, '%'))
            order by e.id.studentId asc, e.id.courseId asc
            """)
    List<EnrollmentViewDTO> searchByCourseName(@Param("keyword") String keyword);

    @Query("""
            select new com.example.enrollment.dto.EnrollmentViewDTO(
                e.id.studentId,
                e.id.courseId,
                c.courseName,
                c.courseType,
                e.enrollTime
            )
            from Enrollment e
            join e.course c
            where lower(c.courseType) like lower(concat('%', :keyword, '%'))
            order by e.id.studentId asc, e.id.courseId asc
            """)
    List<EnrollmentViewDTO> searchByCourseType(@Param("keyword") String keyword);
}
