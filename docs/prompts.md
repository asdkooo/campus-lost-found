# AI 使用说明与核心 prompt

本项目使用 AI 工具（Muse）辅助生成核心代码框架，组员负责理解、调试、修改和讲解。以下为核心 prompt 原文要点及对应文件。

## 1. 认证模块

Prompt：「用 Spring Boot + JdbcTemplate 实现注册/登录/退出：注册校验用户名唯一、密码至少 6 位且含字母和数字、BCrypt 存储；登录发 JWT（带过期），失败统一提示『用户名或密码错误』不区分原因；退出把 token 的 SHA-256 哈希写入 token_blacklist 表，拦截器校验黑名单，旧 token 再访问返回 401；任何接口不返回密码字段。」

对应文件：service/AuthService.java、security/JwtUtil.java、security/AuthInterceptor.java、dao/TokenBlacklistDao.java。
人工修改：[待填：组员实际调试/修改记录，如调整过期时间、错误文案等]

## 2. RBAC 权限校验

Prompt：「实现 RBAC：sys_user、sys_role、sys_permission、sys_user_role、sys_role_permission 五张表；自定义注解 @RequirePermission + HandlerInterceptor，在每个接口后端校验权限字符串（如 lost:create、claim:review），无权限返回 403；权限每次请求从数据库实时读取，管理员改权限后重新登录即生效；普通用户只能修改/删除自己发布的数据，改 ID 越权返回 403；GET /auth/me 返回当前用户角色和权限列表。」

对应文件：security/RequirePermission.java、security/AuthInterceptor.java、service/UserService.java、service/RoleService.java。
人工修改：[待填]

## 3. 核心业务流程

Prompt：「失物/拾物状态流转：待审核 PENDING_REVIEW →（审核员通过）已发布 PUBLISHED /（驳回）REJECTED；学生对已发布物品提交认领单（PENDING），审核员通过后认领单 APPROVED 且物品变已认领 CLAIMED，驳回则认领单 REJECTED；已认领物品由审核员确认归还变 RETURNED；所有非法状态跳转在 Service 层抛业务异常拒绝；列表接口服务端分页 + 状态/关键词筛选。」

对应文件：service/LostItemService.java、service/FoundItemService.java、service/ClaimService.java、model/ItemStatus.java、model/ClaimStatus.java。
人工修改：[待填]
