DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS courses;

CREATE TABLE courses (
    course_id VARCHAR(20) NOT NULL,
    course_name VARCHAR(50) NOT NULL,
    course_type VARCHAR(20) NOT NULL,
    capacity INT NOT NULL DEFAULT 50,
    PRIMARY KEY (course_id)
);

CREATE INDEX idx_courses_course_type ON courses(course_type);
CREATE INDEX idx_courses_course_name ON courses(course_name);

CREATE TABLE enrollments (
    student_id VARCHAR(20) NOT NULL,
    course_id VARCHAR(20) NOT NULL,
    enroll_time DATETIME NOT NULL,
    PRIMARY KEY (student_id, course_id),
    CONSTRAINT fk_enrollments_course FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

CREATE INDEX idx_enrollments_student_id ON enrollments(student_id);
CREATE INDEX idx_enrollments_course_id ON enrollments(course_id);
