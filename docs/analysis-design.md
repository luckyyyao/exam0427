# 高校选课管理系统设计说明

## 1. 目标

本项目实现“学生选课基础处理工具”，聚焦以下核心流程：

- CSV 批量导入选课记录
- 基于 `studentId + courseId` 的去重
- 课程信息自动分类与更新
- 结果按学生与课程排序输出
- 基于数据库的关键词检索
- 页面展示处理结果

## 2. 技术方案

- Java 17
- Spring Boot 3.3.x
- Spring Web + Thymeleaf
- Spring Data JPA
- MySQL 作为主数据库
- H2 作为测试数据库

## 3. 分层设计

- `controller`
  - 负责页面路由与 API 接口暴露
  - 不编写业务逻辑
- `service`
  - 负责 CSV 解析、规则校验、自动分类、去重、事务处理
- `repository`
  - 负责课程与选课记录的数据库访问
- `entity / dto`
  - `entity` 映射数据库
  - `dto` 用于前后端交互与页面展示

## 4. 导入流程

1. 前端提交多行 CSV 文本。
2. Service 将每一行拆分为 `studentId, courseId, courseName, courseType`。
3. 对 `studentId` 和 `courseId` 做正则校验。
4. 若 `courseType` 缺省或不在允许范围内，则按课程名称自动识别。
5. 用 `LinkedHashMap` 对本次导入做去重，保留首次出现的 `studentId + courseId`。
6. 先批量保存或更新 `courses`。
7. 再根据复合主键过滤数据库中已存在的选课记录。
8. 对新增选课记录执行 `saveAll`。
9. 最终从数据库查询完整结果并按 `studentId, courseId` 排序返回。

## 5. 去重规则

- 去重主键：`studentId + courseId`
- 与 `courseName` 无关
- 同一批 CSV 中重复记录保留首次出现的数据
- 数据库层通过 `PRIMARY KEY(student_id, course_id)` 做最终约束

## 6. 检索设计

检索字段支持：

- `studentId`
- `courseId`
- `courseName`
- `courseType`

实现方式：

- Repository 使用 JPQL 构造 `EnrollmentViewDTO`
- 通过 `join e.course c` 同时获取课程名称与课程类型
- 所有查询统一按 `studentId ASC, courseId ASC` 排序

## 7. 性能考虑

- `courses.course_name`、`courses.course_type` 建索引
- `enrollments.student_id`、`enrollments.course_id` 建索引
- 批量导入时优先使用 `findAllById` + `saveAll`
- `importCsv` 使用事务，避免部分成功导致数据不一致
