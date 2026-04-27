你是一个资深 Java/Spring Boot 开发助手。请基于以下需求，帮我生成一个完整可运行的“高校选课管理系统 - 学生选课基础处理工具”。

## 一、项目基本要求

1. 使用 Java 17。
2. 使用 Spring Boot 3.x。
3. 使用 Maven 构建。
4. 使用 Spring Web。
5. 使用 Spring Data JPA 访问数据库。
6. 使用 MySQL 作为主数据库。
8. 前端使用 Thymeleaf 或原生 HTML + CSS + JavaScript，不要使用 Vue、React、Angular 等复杂前端框架。
9. 严格遵循 Controller → Service → Repository → Entity/DTO 分层结构。
10. 禁止把业务逻辑写在 Controller 中。
11. 项目需要可以通过 `mvn spring-boot:run` 启动。

## 二、业务背景

开发一个高校选课管理系统中的学生选课基础处理工具。

系统需要支持：

1. CSV 批量导入学生选课记录。
2. 选课记录去重。
3. 选课记录排序。
4. 选课记录格式化输出。
5. 按课程类型分类。
6. 按关键词检索。
7. 页面展示处理后的选课数据。
8. 数据必须保存到数据库中。

## 三、数据库表要求

请至少实现以下两张已知业务表。

### 1. courses 表

字段：

- course_id VARCHAR(20)，课程ID，主键，例如 C000001。
- course_name VARCHAR(50)，课程名称。
- course_type VARCHAR(20)，课程类型，支持 公共课、专业课、选修课。
- capacity INT，课程容量。

建表要求：

- course_id 为主键。
- course_type 需要建立普通索引。
- course_name 需要建立普通索引。

### 2. enrollments 表

字段：

- student_id VARCHAR(20)，学生ID，格式为 S + 6位数字，例如 S000001。
- course_id VARCHAR(20)，课程ID，格式为 C + 6位数字，例如 C000001。
- enroll_time DATETIME，选课时间。

建表要求：

- 使用复合主键 PRIMARY KEY(student_id, course_id)。
- course_id 外键关联 courses(course_id)。
- student_id 建立索引。
- course_id 建立索引。
- 复合主键需要用于实现“学生ID + 课程ID完全一致视为重复记录”的去重规则。

## 四、实体类要求

请创建以下 JPA 实体类：

1. Course
   - 映射 courses 表。
   - 字段包括 courseId、courseName、courseType、capacity。

2. Enrollment
   - 映射 enrollments 表。
   - 使用复合主键。
   - 字段包括 EnrollmentId id、Course course、enrollTime。

3. EnrollmentId
   - 使用 @Embeddable。
   - 包含 studentId 和 courseId。
   - 正确重写 equals 和 hashCode。

4. DTO
   - CsvImportRequest：接收前端提交的 CSV 文本。
   - EnrollmentViewDTO：返回页面展示数据，包含 studentId、courseId、courseName、courseType、enrollTime。

### 已有实体类 - 选课记录实体类
```java
/**
 * 选课记录实体类
 */
class EnrollRecord {
    /**
     * 学生ID，格式：S+6位数字
     */
    private String studentId;
    
    /**
     * 课程ID，格式：C+6位数字
     */
    private String courseId;
    
    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 全参构造器
     */
    public EnrollRecord(String studentId, String courseId, String courseName) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.courseName = courseName;
    }

    // getter 和 setter 方法
    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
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

    /**
     * 重写toString方法，满足输出格式要求
     */
    @Override
    public String toString() {
        return String.format("学生ID：%s，课程ID：%s，课程名称：%s", studentId, courseId, courseName);
    }
}
```

## 五、后端功能需求

### 1. CSV 批量导入

前端通过文本框提交多行 CSV 数据。

CSV 格式：

studentId,courseId,courseName,courseType

示例：

S000001,C000001,Java程序设计,专业课
S000002,C000003,计算机网络,公共课
S000003,C000005,艺术鉴赏,选修课

要求：

1. 每行一条选课记录。
2. 支持一次导入不少于 500 条记录。
3. 如果 courseType 缺省，则根据 courseName 自动识别课程类型。
4. 如果某行字段不足 3 个，则跳过该行。
5. 如果 studentId 不符合 `S + 6位数字` 格式，则跳过该行。
6. 如果 courseId 不符合 `C + 6位数字` 格式，则跳过该行。
7. 导入过程中，需要先保存或更新 courses 表，再保存 enrollments 表。
8. 如果 courses 表已存在相同 courseId，可以更新 courseName 和 courseType。
9. 如果 enrollments 表已存在相同 studentId + courseId，则视为重复选课记录，直接跳过。
10. 导入完成后，返回数据库中处理后的完整选课记录列表。

### 2. 去重规则

去重规则：

- studentId + courseId 完全一致视为重复记录。
- 去重与 courseName 无关。
- 重复记录直接移除。
- 本次 CSV 导入中重复的数据保留首次出现的记录。
- 数据库中通过 enrollments 表复合主键 PRIMARY KEY(student_id, course_id) 防止重复。

### 3. 排序规则

排序规则：

- 先按 studentId 升序。
- studentId 相同时，按 courseId 升序。
- 排序应尽量通过数据库 ORDER BY 完成。

### 4. 输出要求

后端返回处理后的列表。

同时在控制台逐行打印格式化信息：

学生ID：XXX，课程ID：XXX，课程名称：XXX，课程类型：XXX

### 5. 课程分类

在去重、排序基础上，增加课程分类功能。

课程类型支持：

- 公共课
- 专业课
- 选修课

如果 CSV 中没有 courseType，则根据课程名称自动识别：

- 课程名称包含 Java、程序、算法、数据库、计算机、网络，识别为 专业课。
- 课程名称包含 英语、数学、体育、政治，识别为 公共课。
- 其他识别为 选修课。

### 6. 选课检索

支持按以下字段检索：

- studentId
- courseId
- courseName
- courseType

检索要求：

1. 后端通过数据库查询实现。
2. 支持关键词模糊匹配。
3. 结果仍然按 studentId 升序、courseId 升序。
4. 如果没有匹配结果，后端返回空数组，由前端显示“无匹配选课记录”。

### 7. 性能要求

1. 1000 条以上记录检索/排序响应时间 ≤ 1 秒。
2. 支持单次 ≥ 500 条批量导入。
3. 通过数据库索引优化查询。
4. enrollments 表需要对 student_id、course_id 建立索引。
5. courses 表需要对 course_name、course_type 建立索引。
6. 导入时使用批量保存 saveAll，避免每条数据都进行过多数据库查询。
7. Service 方法需要合理使用 @Transactional。

## 六、接口设计要求

请实现以下接口。

### 1. GET /

返回首页页面。

### 2. GET /api/enrollments

返回数据库中的全部选课记录。

返回字段：

- studentId
- courseId
- courseName
- courseType
- enrollTime

要求：

- 按 studentId 升序、courseId 升序。

### 3. POST /api/enrollments/import

接收 JSON：

{
  "csvText": "S000001,C000001,Java程序设计,专业课\nS000002,C000003,计算机网络,公共课"
}

处理 CSV 导入，并返回处理后的完整选课记录列表。

### 4. GET /api/enrollments/search

查询参数：

- type：studentId/courseId/courseName/courseType
- keyword：关键词

返回匹配结果。

如果没有匹配结果，返回空数组。

## 七、前端页面需求

请设计一个简单页面，包含以下功能：

### 1. CSV 数据批量导入

页面上有一个 textarea，用户可以输入多行 CSV 数据。

示例：

S000001,C000001,Java程序设计,专业课
S000002,C000003,计算机网络,公共课
S000003,C000005,艺术鉴赏,选修课

点击“导入”按钮后，将 textarea 内容通过 POST /api/enrollments/import 提交到 Spring Boot 后端。

### 2. 数据展示

页面加载时调用 GET /api/enrollments。

展示数据库中的选课数据。

展示字段：

- 学生ID
- 课程ID
- 课程名称
- 课程类型
- 选课时间

可以用简单 HTML table 展示。

### 3. 检索功能

页面提供：

- 一个下拉框选择检索字段：学生ID、课程ID、课程名称、课程类型。
- 一个输入框输入关键词。
- 一个“检索”按钮。

点击检索后调用：

GET /api/enrollments/search?type=xxx&keyword=xxx

如果结果为空，页面显示：

无匹配选课记录

### 4. 分类展示

页面可以按课程类型显示，也可以在表格中展示 courseType 字段。

样式简单清晰即可，不需要复杂美化。

## 八、项目结构要求

请按如下结构生成项目：

src/main/java/com/example/enrollment/
├── EnrollmentApplication.java
├── controller/
│   └── EnrollmentController.java
├── service/
│   ├── EnrollmentService.java
│   └── impl/EnrollmentServiceImpl.java
├── repository/
│   ├── CourseRepository.java
│   └── EnrollmentRepository.java
├── entity/
│   ├── Course.java
│   ├── Enrollment.java
│   └── EnrollmentId.java
└── dto/
    ├── CsvImportRequest.java
    └── EnrollmentViewDTO.java

src/main/resources/
├── templates/
│   └── index.html
├── application.yml
├── schema.sql
└── data.sql

src/test/java/com/example/enrollment/
└── EnrollmentServiceTest.java

docs/
├── ai-prompt.md
├── analysis-design.md
└── sql-design.sql

## 九、schema.sql 要求

请生成 schema.sql，包含：

1. courses 表。
2. enrollments 表。
3. 主键。
4. 外键。
5. 必要索引。

enrollments 表必须使用：

PRIMARY KEY(student_id, course_id)

## 十、data.sql 要求

请生成 data.sql，插入几条样例课程和选课记录。

样例数据需要覆盖：

1. 公共课。
2. 专业课。
3. 选修课。
4. 多个学生。
5. 多门课程。

## 十一、Repository 要求

CourseRepository：

- 继承 JpaRepository<Course, String>。

EnrollmentRepository：

- 继承 JpaRepository<Enrollment, EnrollmentId>。
- 提供查询全部选课记录的方法，要求 join course 并按 studentId、courseId 排序。
- 提供按 studentId、courseId、courseName、courseType 检索的方法。
- 返回结果需要包含课程名称和课程类型。

## 十二、Service 要求

EnrollmentService 至少包含：

1. List<EnrollmentViewDTO> findAll()
2. List<EnrollmentViewDTO> importCsv(String csvText)
3. List<EnrollmentViewDTO> search(String type, String keyword)

EnrollmentServiceImpl 中实现：

1. CSV 解析。
2. studentId、courseId 格式校验。
3. courseType 自动识别。
4. 本次导入去重。
5. 保存或更新课程信息。
6. 保存选课记录。
7. 捕获重复选课记录或提前过滤。
8. 查询并返回排序后的数据。
9. 控制台逐行打印格式化信息。

## 十三、测试要求

请补充单元测试或集成测试，至少覆盖：

1. studentId + courseId 相同的记录会被去重。
2. 去重与 courseName 无关。
3. 去重后按 studentId、courseId 升序排序。
4. 按课程名称检索能返回正确结果。
5. 按课程类型检索能返回正确结果。
6. courseType 缺省时可以自动识别课程类型。
7. 数据导入后确实保存到数据库。

## 十四、README 要求

请生成 README.md，包含：

1. 项目简介。
2. 技术栈。
3. 数据库设计说明。
4. 运行方式。
5. MySQL 建库说明。
6. CSV 示例。
7. 接口说明。
8. 页面使用说明。
9. AI 工具说明：
   - 使用的 AI 编程工具：Codex CLI。
   - 给 AI 的完整提示词保存在 docs/ai-prompt.md。
   - 说明哪些代码由 AI 生成。


请直接生成完整可运行代码。