# 学生选课系统

基于 Java 21、Spring Boot 3.5、Thymeleaf、Spring Security、Spring Data JPA 和 MySQL 8.0 的课程设计项目。系统按学生、教师、管理员三类角色拆分权限和页面，MySQL 使用 Docker Compose 单独启动。

## 功能清单

### 学生端

- 登录并查看个人信息
- 浏览课程，执行选课、退课
- 查看个人课表
- 查询已修课程成绩

### 教师端

- 登录后查看自己课程的选课学生名单
- 按课程录入和修改学生成绩

### 管理员端

- 管理学生、教师、管理员账号
- 录入和维护课程信息
- 发布选课通知

## 技术栈

- Java 21
- Spring Boot 3.5.8
- Spring Security
- Spring Data JPA
- Thymeleaf
- MySQL 8.0
- Docker Compose

## 运行步骤

1. 启动 MySQL 容器：

```bash
docker compose up -d mysql
```

2. 启动 Spring Boot 应用：

```bash
./mvnw spring-boot:run
```

3. 打开系统：

```text
http://127.0.0.1:8080
```

MySQL 暴露在本机 `3307` 端口，应用连接配置在 `src/main/resources/application.yml`。首次启动时，`DataInitializer` 会写入演示账号、课程、选课记录和通知。

## 演示账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 学生 | `student1` | `student123` |
| 学生 | `student2` | `student123` |
| 教师 | `teacher1` | `teacher123` |
| 教师 | `teacher2` | `teacher123` |
| 管理员 | `admin` | `admin123` |

## 测试

```bash
./mvnw test
```

如果本机 Maven 镜像无法解析 Surefire 依赖，可以临时使用只走 Maven Central 的 settings 文件后再执行测试。

## 任务拆分与提交

已按小功能拆分并提交：

| 提交 | 说明 |
| --- | --- |
| `chore: bootstrap Spring Boot project` | 创建 Spring Boot 项目骨架 |
| `chore: configure MySQL docker runtime` | 配置 Docker MySQL 和应用数据源 |
| `feat: add course selection domain model` | 增加用户、课程、选课、通知等领域模型和初始数据 |
| `feat: add role-based login flow` | 增加登录、角色路由和基础页面框架 |
| `feat: implement student course workflows` | 实现学生个人信息、选退课、课表、成绩 |
| `feat: implement teacher grade workflows` | 实现教师名单查看和成绩录入 |
| `feat: add admin account management` | 实现管理员账号维护 |
| `feat: add admin course and notice management` | 实现课程维护和通知发布 |
| `fix: prevent mobile table overflow` | 修复移动端表格横向溢出 |
| `docs: add project guide and defense deck` | 增加运行说明和答辩 PPT |

## 答辩材料

答辩 PPT 已生成在：

```text
docs/学生选课系统答辩.pptx
```

PPT 包含任务拆分、技术架构、数据模型、学生端/教师端/管理员端功能讲解，以及真实系统截图。
