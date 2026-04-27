package com.example.enrollment;

import com.example.enrollment.dto.EnrollmentViewDTO;
import com.example.enrollment.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class EnrollmentServiceTest {

    @Autowired
    private EnrollmentService enrollmentService;

    @Test
    void shouldDeduplicateByStudentIdAndCourseIdEvenWhenCourseNameDiffers() {
        String csv = """
                S910001,C910001,Java基础,专业课
                S910001,C910001,算法导论,专业课
                S910002,C910002,大学英语,公共课
                """;

        enrollmentService.importCsv(csv);

        List<EnrollmentViewDTO> matched = enrollmentService.search("studentId", "S91000");
        assertThat(matched).hasSize(2);
        assertThat(matched)
                .filteredOn(item -> item.getStudentId().equals("S910001") && item.getCourseId().equals("C910001"))
                .hasSize(1);
    }

    @Test
    void shouldReturnSortedRecordsByStudentIdThenCourseIdAfterImport() {
        String csv = """
                S920003,C920002,艺术导论,选修课
                S920001,C920003,数据库系统,专业课
                S920001,C920001,大学体育,公共课
                """;

        enrollmentService.importCsv(csv);

        List<EnrollmentViewDTO> matched = enrollmentService.search("studentId", "S920");
        assertThat(matched).extracting(EnrollmentViewDTO::getStudentId, EnrollmentViewDTO::getCourseId)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("S920001", "C920001"),
                        org.assertj.core.groups.Tuple.tuple("S920001", "C920003"),
                        org.assertj.core.groups.Tuple.tuple("S920003", "C920002")
                );
    }

    @Test
    void shouldSearchByCourseName() {
        String csv = "S930001,C930001,高级数据库系统,";

        enrollmentService.importCsv(csv);

        List<EnrollmentViewDTO> matched = enrollmentService.search("courseName", "数据库");
        assertThat(matched).extracting(EnrollmentViewDTO::getCourseId).contains("C930001");
    }

    @Test
    void shouldSearchByCourseType() {
        String csv = "S940001,C940001,大学政治,";

        enrollmentService.importCsv(csv);

        List<EnrollmentViewDTO> matched = enrollmentService.search("courseType", "公共课");
        assertThat(matched)
                .filteredOn(item -> item.getCourseId().equals("C940001"))
                .hasSize(1);
    }

    @Test
    void shouldInferCourseTypeWhenMissing() {
        String csv = "S950001,C950001,计算机组成原理,";

        enrollmentService.importCsv(csv);

        List<EnrollmentViewDTO> matched = enrollmentService.search("courseId", "C950001");
        assertThat(matched).singleElement().satisfies(item -> {
            assertThat(item.getCourseType()).isEqualTo("专业课");
            assertThat(item.getCourseName()).isEqualTo("计算机组成原理");
        });
    }

    @Test
    void shouldPersistImportedDataToDatabase() {
        String csv = """
                S960001,C960001,创新创业基础,选修课
                S960002,C960002,高等数学,公共课
                """;

        enrollmentService.importCsv(csv);

        List<EnrollmentViewDTO> all = enrollmentService.findAll();
        assertThat(all).extracting(EnrollmentViewDTO::getCourseId).contains("C960001", "C960002");
        assertThat(all).extracting(EnrollmentViewDTO::getStudentId).contains("S960001", "S960002");
    }
}
