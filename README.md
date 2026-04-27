# 高校选课管理系统 - 学生选课基础处理工具

## 项目简介

这是一个基于 Spring Boot 3 和 Java 17 的高校选课管理系统基础工具，支持 CSV 批量导入学生选课记录、去重、自动课程分类、关键词检索以及页面展示。

## 技术栈

- Java 17
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- Thymeleaf
- Maven
- MySQL 8.x
- H2（仅测试环境使用）

## 数据库设计说明

### courses

- 主键：`course_id`
- 字段：`course_name`、`course_type`、`capacity`
- 索引：`course_name`、`course_type`

### enrollments

- 复合主键：`PRIMARY KEY(student_id, course_id)`
- 外键：`course_id -> courses(course_id)`
- 字段：`enroll_time`
- 索引：`student_id`、`course_id`

去重规则基于 `student_id + course_id`，与 `course_name` 无关。

## 运行方式

### 1. 环境要求

- JDK 17
- Maven 3.9+
- MySQL 8.x

### 2. MySQL 建库说明

先创建数据库：

```sql
CREATE DATABASE enrollment_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

默认连接配置如下，可通过环境变量覆盖：

- `DB_HOST=localhost`
- `DB_PORT=4406`
- `DB_NAME=enrollment_db`
- `DB_USERNAME=root`
- `DB_PASSWORD=root`

以上默认值对应当前已验证可运行的 Docker MySQL 配置。

如果你使用本机 MySQL 3306 或自定义账号密码，请自行覆盖这些环境变量，例如：

```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=enrollment_db
export DB_USERNAME=root
export DB_PASSWORD=你的密码
```

### 3. 启动项目

先确认 Maven 使用的是 Java 17：

```bash
mvn -version
```

如果输出的 `Java version` 不是 17，请先切换 `JAVA_HOME`，例如：

```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH
```

如果你使用 Docker MySQL 且数据库尚未手动创建，本项目会通过 JDBC 参数自动创建 `enrollment_db`。

然后启动项目：

```bash
mvn spring-boot:run
```

启动后访问：

```text
http://localhost:8080/
```

## CSV 示例

```text
S000001,C000001,Java程序设计,专业课
S000002,C000003,计算机网络,公共课
S000003,C000005,艺术鉴赏,选修课
S000004,C000006,高等数学,
```

说明：

- 每行一条记录
- 字段不足 3 个会跳过
- `studentId` 必须满足 `S + 6位数字`
- `courseId` 必须满足 `C + 6位数字`
- `courseType` 为空时自动识别

## 接口说明

### GET /

- 返回首页页面

### GET /api/enrollments

- 返回所有选课记录
- 按 `studentId ASC, courseId ASC` 排序

### POST /api/enrollments/import

请求体：

```json
{
  "csvText": "S000001,C000001,Java程序设计,专业课\nS000002,C000003,计算机网络,公共课"
}
```

返回值：

- 数据库中处理后的完整选课记录列表

### GET /api/enrollments/search

查询参数：

- `type=studentId|courseId|courseName|courseType`
- `keyword=关键词`

示例：

```text
/api/enrollments/search?type=courseName&keyword=数据库
```

## 页面使用说明

首页提供三个主要功能：

1. 在左侧输入 CSV 文本后点击“导入”。
2. 页面加载时自动获取全部选课数据并展示在表格中。
3. 右侧支持按学生ID、课程ID、课程名称、课程类型检索，空结果会显示“无匹配选课记录”。

## 测试说明

执行测试：

```bash
mvn test
```

测试覆盖：

- 复合主键去重
- 去重与课程名称无关
- 排序规则
- 课程名称检索
- 课程类型检索
- 课程类型自动识别
- 导入后数据持久化

## AI 工具说明

- 使用的 AI 编程工具：Codex CLI
- 给 AI 的完整提示词保存在 `docs/ai-prompt.md`
- 由 AI 生成的内容包括：项目骨架、后端业务代码、前端页面、SQL 初始化脚本、测试代码、README 与 `docs` 说明文档
