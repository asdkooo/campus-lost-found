USE lost_found;

INSERT IGNORE INTO sys_role (id, code, name, description) VALUES
  (1, 'admin', '超级管理员', '系统管理与全部业务权限'),
  (2, 'auditor', '招领中心审核员', '审核物品发布与认领申请、确认归还'),
  (3, 'student', '普通学生', '发布失物/拾物、申请认领、管理自己的数据');

INSERT IGNORE INTO sys_permission (id, code, name) VALUES
  (1, 'user:manage', '用户管理'),
  (2, 'role:manage', '角色管理'),
  (3, 'lost:view', '查看失物'),
  (4, 'lost:create', '发布失物'),
  (5, 'lost:update', '修改失物'),
  (6, 'lost:delete', '删除失物'),
  (7, 'lost:review', '审核失物'),
  (8, 'found:view', '查看拾物'),
  (9, 'found:create', '发布拾物'),
  (10, 'found:update', '修改拾物'),
  (11, 'found:delete', '删除拾物'),
  (12, 'found:review', '审核拾物'),
  (13, 'claim:view', '查看认领'),
  (14, 'claim:create', '申请认领'),
  (15, 'claim:review', '审核认领'),
  (16, 'item:return', '确认归还');

INSERT IGNORE INTO sys_role_permission (role_id, permission_id) VALUES
  (1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8),
  (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16),
  (2, 3), (2, 7), (2, 8), (2, 12), (2, 13), (2, 15), (2, 16),
  (3, 3), (3, 4), (3, 5), (3, 6), (3, 8), (3, 9), (3, 10), (3, 11), (3, 13), (3, 14);

-- 演示账号密码（明文仅用于本地演示，哈希为 BCrypt）：
-- admin / Admin@123，auditor / Audit@123，student / Student@123
INSERT IGNORE INTO sys_user (id, username, password_hash, nickname, status) VALUES
  (1, 'admin', '$2b$10$ex/1mNU8I9QhdK7PG7lhau09GXFbDsCK/lxI2nmXyjmqOCrIyqbeq', '管理员', 1),
  (2, 'auditor', '$2b$10$vI7oHJI.vphOLFnOZVp/ue.aUcq1lZXCDgZ5MtnjxXLLPjUvqyNpa', '审核员', 1),
  (3, 'student', '$2b$10$3y90fFX9nYZz/FzRyBdGwue4/ybD30.jYAiZQfeBZBqo3JVo6A5Hm', '学生小李', 1);

INSERT IGNORE INTO sys_user_role (user_id, role_id) VALUES (1, 1), (2, 2), (3, 3);

INSERT IGNORE INTO lost_item (id, publisher_id, name, category, place, description, status) VALUES
  (1, 3, '黑色钱包', '钱包', '图书馆二楼', '内有校园卡', 'PUBLISHED');
INSERT IGNORE INTO found_item (id, publisher_id, name, category, place, description, status) VALUES
  (1, 2, '蓝色雨伞', '日用品', '教学楼A门口', '长柄雨伞', 'PUBLISHED');
INSERT IGNORE INTO claim_record (id, item_type, item_id, applicant_id, proof, status) VALUES
  (1, 'FOUND', 1, 3, '伞柄有姓名贴', 'PENDING');
