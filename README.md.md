# 校园失物招领系统

## 1. 项目简介

校园里丢失/拾到物品后，信息分散在各个群里，难查找、难认领、易冒领。本系统提供统一平台：学生发布失物或拾物信息，招领中心审核员审核后公开展示，失主提交认领申请并经审核员核对证明后完成认领与归还，全过程有状态记录、可追溯。

目标用户：全校学生（发布/认领）、失物招领中心审核员（审核）、系统管理员（用户与权限管理）。

## 2. 团队与分工表

> 分工与 Git 提交记录一致，两人各 50%。

| 姓名 | 学号 | 负责模块 | 主要文件/目录 | 贡献比例 |
| --- | --- | --- | --- | --- |
| 李喆 | 24219111101 | 认证与 RBAC 安全、失物模块、用户管理、前端管理与拾物/认领页 | backend/.../security、service/LostItemService、frontend/src/views/AdminUsers.vue、AdminRoles.vue、FoundList.vue、Claims.vue | 50% |
| 陈栎鑫 | 24219111123 | 数据库、拾物与认领模块、角色权限、前端登录/列表/审核页 | backend/src/main/resources/schema.sql、data.sql、service/FoundItemService、service/ClaimService、frontend/src/views/Login.vue、LostList.vue、Review.vue | 50% |

## 3. 技术栈

| 组件 | 版本 |
| --- | --- |
| JDK | 17 |
| Spring Boot | 3.2.5 |
| 数据访问 | Spring JdbcTemplate |
| 数据库 | MySQL 8（utf8mb4） |
| 认证 | JWT（jjwt 0.12.5）+ BCrypt（spring-security-crypto） |
| 参数校验 | Spring Validation（Bean Validation） |
| 接口文档 | springdoc-openapi 2.3.0（Swagger UI） |
| 测试 | JUnit 5 + Mockito + MockMvc + JaCoCo 0.8.11 |
| 前端 | Vue 3.4 + Vite 5 + vue-router 4 + axios 1.7 |

## 4. 系统架构

```mermaid
flowchart LR
    U[浏览器] --> F[Vue 3 前端 :5173]
    F -->|HTTP + JWT| B[Spring Boot 后端 :8080]
    B --> DB[(MySQL lost_found)]
```

后端包结构（com.campus.lostfound）：

- controller：只做参数接收与返回（Auth/User/Role/LostItem/FoundItem/Claim 共 6 个）
- service：业务逻辑与状态流转校验（6 个 Service）
- dao：JdbcTemplate 数据访问（User/Role/TokenBlacklist/LostItem/FoundItem/Claim 共 6 个）
- security：JwtUtil、AuthInterceptor、@RequirePermission、AuthContext
- dto：请求/响应对象（不直接返回数据库实体）
- model：内部数据记录与状态常量
- common：ApiResult 统一返回、PageResult、BizException、全局异常处理
- config：拦截器注册、BCrypt Bean

一次请求从登录到权限校验的流程：

```mermaid
sequenceDiagram
    participant C as 前端
    participant I as AuthInterceptor
    participant S as Service
    participant DB as MySQL
    C->>S: POST /api/auth/login
    S->>DB: 查用户 + BCrypt 校验
    S-->>C: JWT（2 小时过期）
    C->>I: 业务请求 + Bearer JWT
    I->>I: 验签、查 token_blacklist、查账号状态
    I->>DB: 实时查该用户角色与权限
    I->>I: 校验 @RequirePermission
    I->>S: 放行（AuthContext 写入当前用户）
    S->>S: 数据归属校验（只能改自己的数据）
    S-->>C: {code, message, data}
```

## 5. RBAC 设计

角色列表：

| 角色编码 | 名称 | 说明 |
| --- | --- | --- |
| admin | 超级管理员 | 用户/角色管理 + 全部业务权限 |
| auditor | 招领中心审核员 | 审核物品发布与认领、确认归还 |
| student | 普通学生 | 发布失物/拾物、申请认领、管理自己的数据 |

角色 × 权限矩阵（● 表示拥有）：

| 权限 | admin | auditor | student |
| --- | :---: | :---: | :---: |
| user:manage | ● | | |
| role:manage | ● | | |
| lost:view | ● | ● | ● |
| lost:create | ● | | ● |
| lost:update | ● | | ● |
| lost:delete | ● | | ● |
| lost:review | ● | ● | |
| found:view | ● | ● | ● |
| found:create | ● | | ● |
| found:update | ● | | ● |
| found:delete | ● | | ● |
| found:review | ● | ● | |
| claim:view | ● | ● | ● |
| claim:create | ● | | ● |
| claim:review | ● | ● | |
| item:return | ● | ● | |

校验实现位置：注解 `security/RequirePermission.java` 标注在 Controller 方法/类上；`security/AuthInterceptor.java` 在请求进入时验签、查黑名单、从数据库实时加载权限并比对，无权限直接返回 403；数据归属校验在 `service/LostItemService.checkOwner`、`service/ClaimService` 中执行。权限存数据库表 sys_role_permission，管理员修改后用户重新登录（实际每次请求实时读取）即生效，不写死代码。

## 6. 数据库设计

```mermaid
erDiagram
    sys_user ||--o{ sys_user_role : has
    sys_role ||--o{ sys_user_role : assigned
    sys_role ||--o{ sys_role_permission : has
    sys_permission ||--o{ sys_role_permission : granted
    sys_user ||--o{ lost_item : publishes
    sys_user ||--o{ found_item : publishes
    sys_user ||--o{ claim_record : applies
    lost_item ||--o{ claim_record : "claimed (item_type+item_id)"
    found_item ||--o{ claim_record : "claimed (item_type+item_id)"
```

共 9 张表：

| 表 | 用途 |
| --- | --- |
| sys_user | 用户账号（用户名唯一、BCrypt 密码哈希、启用/禁用状态） |
| sys_role | 角色（admin/auditor/student） |
| sys_permission | 接口级权限点（如 lost:create） |
| sys_user_role | 用户-角色多对多 |
| sys_role_permission | 角色-权限多对多 |
| lost_item | 失物信息及状态 |
| found_item | 拾物信息及状态 |
| claim_record | 认领单（item_type+item_id 关联失物或拾物，申请人/审核人关联 sys_user） |
| token_blacklist | 已退出登录的 token 哈希及过期时间 |

建表与种子数据：backend/src/main/resources/schema.sql、data.sql，可一键执行。

物品状态：PENDING_REVIEW 待审核 → PUBLISHED 已发布 → CLAIMED 已认领 → RETURNED 已归还；审核驳回为 REJECTED。
认领单状态：PENDING 待审核 → APPROVED 通过 / REJECTED 驳回。

## 7. 功能清单（按角色）

admin：用户管理（增删改查、禁用/启用、分配角色）、角色管理（增删改查、分配权限）、全部业务功能。
auditor：查看失物/拾物、审核物品发布（通过/驳回）、审核认领单、确认归还、查看全部认领单。
student：注册/登录、发布与管理自己的失物/拾物、浏览已发布物品、提交认领申请、查看/删除自己的认领单。

已知未完成/限制：无图片上传（image 字段仅存 URL 文本）；后台分类仅为物品 category 文本字段，无独立分类维护页；无 WebSocket 实时推送。

## 8. 接口文档

启动后端后访问 Swagger UI：http://localhost:8080/swagger-ui.html（由 springdoc-openapi 自动生成）。

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | /api/auth/register | 公开 | 注册（默认 student 角色） |
| POST | /api/auth/login | 公开 | 登录，返回 JWT |
| POST | /api/auth/logout | 登录 | 退出，token 入黑名单 |
| GET | /api/auth/me | 登录 | 当前用户角色与权限 |
| GET | /api/users | user:manage | 用户分页列表 |
| POST | /api/users | user:manage | 新建用户 |
| GET | /api/users/{id} | user:manage | 用户详情 |
| PUT | /api/users/{id} | user:manage | 修改昵称 |
| PUT | /api/users/{id}/status | user:manage | 禁用/启用 |
| PUT | /api/users/{id}/roles | user:manage | 分配角色 |
| DELETE | /api/users/{id} | user:manage | 删除用户 |
| GET | /api/roles | role:manage | 角色列表（含权限） |
| GET | /api/roles/permissions | role:manage | 全部权限点 |
| POST | /api/roles | role:manage | 新建角色 |
| PUT | /api/roles/{id} | role:manage | 修改角色 |
| PUT | /api/roles/{id}/permissions | role:manage | 分配权限 |
| DELETE | /api/roles/{id} | role:manage | 删除角色 |
| POST | /api/lost | lost:create | 发布失物 |
| GET | /api/lost | lost:view | 失物分页（status/keyword 筛选） |
| GET | /api/lost/{id} | lost:view | 失物详情 |
| PUT | /api/lost/{id} | lost:update | 修改（仅本人/管理员） |
| DELETE | /api/lost/{id} | lost:delete | 删除（仅本人/管理员） |
| PUT | /api/lost/{id}/review | lost:review | 审核发布 |
| PUT | /api/lost/{id}/return | item:return | 确认归还 |
| POST | /api/found | found:create | 发布拾物 |
| GET | /api/found | found:view | 拾物分页 |
| GET | /api/found/{id} | found:view | 拾物详情 |
| PUT | /api/found/{id} | found:update | 修改（仅本人/管理员） |
| DELETE | /api/found/{id} | found:delete | 删除（仅本人/管理员） |
| PUT | /api/found/{id}/review | found:review | 审核发布 |
| PUT | /api/found/{id}/return | item:return | 确认归还 |
| POST | /api/claims | claim:create | 提交认领申请 |
| GET | /api/claims | claim:view | 认领分页（学生只看自己的） |
| GET | /api/claims/{id} | claim:view | 认领详情 |
| DELETE | /api/claims/{id} | claim:create | 删除自己的认领单 |
| PUT | /api/claims/{id}/review | claim:review | 审核认领 |

统一返回格式：{code, message, data}；错误码 400 参数/业务、401 未登录或已失效、403 无权限、404 不存在、500 服务器错误（不返回异常堆栈）。

## 9. 本地运行步骤

环境要求：JDK 17、Maven 3.8+、MySQL 8、Node.js 18+。

```bash
# 1. 建库（一键执行建表 + 种子数据）
mysql -uroot -p < backend/src/main/resources/schema.sql
mysql -uroot -p < backend/src/main/resources/data.sql

# 2. 配置数据库密码（二选一，不要把真实密码提交到仓库）
#    方式一：环境变量 DB_USERNAME / DB_PASSWORD
#    方式二：复制 backend/src/main/resources/application-local.yml.example
#            为 application-local.yml 并填写（该文件已在 .gitignore 中）

# 3. 启动后端（http://localhost:8080）
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local

# 4. 启动前端（http://localhost:5173）
cd frontend
npm install
npm run dev
```

## 10. 演示账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 超级管理员 | admin | Admin@123 |
| 招领中心审核员 | auditor | Audit@123 |
| 普通学生 | student | Student@123 |

（密码在数据库中以 BCrypt 哈希存储，明文仅用于本地教学演示。）

## 11. 测试说明

运行全部测试（一条命令）：

```bash
cd backend
mvn test
```

覆盖率报告（JaCoCo）：运行后打开 backend/target/site/jacoco/index.html。Service 层为主要统计口径，dto/model 已在 JaCoCo 配置中排除。已实测（2026-11-30，JDK 17 + Maven 3.9.9）：78 个测试全部通过，Service 层行覆盖率 87.1%（196/225），其中 AuthService 96.8%、LostItemService 79.1%、FoundItemService 88.4%、ClaimService 72.0%、UserService 100%、RoleService 100%。

![JaCoCo Service 层覆盖率报告](docs/images/jacoco-service-coverage.png)

测试用例清单（共 78 个，JUnit 5 + Mockito + MockMvc）：

- AuthServiceTest（10）：注册成功（含哈希校验）、重复用户名、密码无数字、密码过短、登录成功、密码错误 401、用户不存在同提示、禁用账号 403、退出入黑名单、/me 返回角色权限
- LostItemServiceTest（11）：发布默认待审核、审核通过、审核驳回、已发布再审核被拒、本人修改、他人修改 403、他人删除 403、分页总数、已认领确认归还、未认领确认归还被拒、不存在 404
- FoundItemServiceTest（12）：发布默认待审核、审核通过、审核驳回、已发布再审核被拒、本人修改、他人修改 403、他人删除 403、分页筛选、已发布可认领、待审核认领被拒、已认领确认归还、不存在 404
- UserServiceTest（14）：创建成功且密码 BCrypt 哈希、昵称默认用户名、重复用户名、密码无数字、密码过短、查询带角色、不存在 404、分页、改昵称、启用/禁用状态校验、删除、分配角色、空角色列表
- RoleServiceTest（10）：角色列表含权限、权限列表、创建成功、编码重复、修改成功、修改不存在 404、删除成功、删除不存在 404、分配权限、空权限列表
- ClaimServiceTest（9）：已发布可认领、待审核不可认领、非法 itemType、审核通过联动物品已认领、驳回不联动、重复审核被拒、学生分页只看自己、删他人认领单 403、拾物认领
- AuthInterceptorTest（3）：黑名单 token 返回 401、无权限返回 403、有权限放行
- AuthControllerTest（4）：登录成功、登录失败 401、注册参数校验 400、/me 成功
- LostItemControllerTest（3）：发布成功、分页成功、审核异常 403
- ClaimControllerTest（2）：提交认领成功、查看他人认领单 403

必测场景对照：注册（含重复用户名）✓、登录成功/失败 ✓、退出后旧 Token 失效 ✓（AuthServiceTest.logoutAddsTokenToBlacklist + AuthInterceptorTest.blacklistedTokenRejected401）、无权限 403 ✓、数据归属越权 ✓、业务状态流转合法/非法 ✓、分页 ✓、Controller 层测试 3 个类共 9 个 ✓。

## 12. 附加分申请

暂无已实现的附加分项，不谎称已完成。低成本可选建议（完成后再在此登记做法与验证方式）：

- Docker Compose 一键启动前端 + 后端 + MySQL（+0.5）
- Redis 承担 token 黑名单与热点列表缓存（+0.5，高级中间件，需实质使用两种用途）

## 13. 第三方代码声明

本项目未使用若依、JeecgBoot 等现成后台脚手架，登录、RBAC 与业务代码均为本项目自有实现。使用的开源库：Spring Boot、jjwt、springdoc-openapi、Vue、Vite、vue-router、axios，均为 Maven/npm 依赖引用，未复制其源码。

## 14. AI 使用说明与核心 prompt

使用 AI 工具（Muse）辅助生成核心代码框架与测试骨架，组员负责本地运行、调试、修改与答辩讲解；无法讲解的代码不计入个人工作量。核心 prompt 原文要点与对应文件见 docs/prompts.md，摘要：

1. 认证：「用 Spring Boot + JdbcTemplate 实现注册/登录/退出：用户名唯一、密码至少 6 位含字母和数字、BCrypt 存储；登录发带过期的 JWT，失败统一提示；退出把 token 哈希写入黑名单，旧 token 返回 401。」→ AuthService、JwtUtil、AuthInterceptor
2. RBAC：「五张 RBAC 表 + @RequirePermission 注解 + 拦截器后端校验，无权限 403；权限实时读库；只能改自己的数据；/auth/me 返回角色与权限。」→ security 包、UserService、RoleService
3. 业务流程：「物品 待审核→已发布→已认领→已归还 状态流转，学生发布、审核员审核发布与认领，非法跳转后端拒绝；列表服务端分页 + 筛选。」→ LostItemService、FoundItemService、ClaimService

每条 prompt 对应的组员人工修改记录见 docs/prompts.md。
