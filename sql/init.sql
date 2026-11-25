-- ============================================================
-- 临期食品监管平台 数据库初始化脚本
-- ============================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS food_supervision DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE food_supervision;

-- ============================================================
-- 1. 菜单表
-- ============================================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
  parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
  name VARCHAR(50) NOT NULL COMMENT '菜单名称',
  path VARCHAR(200) DEFAULT '' COMMENT '路由路径',
  component VARCHAR(200) DEFAULT '' COMMENT '组件路径',
  icon VARCHAR(100) DEFAULT '' COMMENT '菜单图标',
  sort_order INT DEFAULT 0 COMMENT '排序',
  menu_type TINYINT DEFAULT 1 COMMENT '菜单类型: 1-目录 2-菜单',
  visible TINYINT DEFAULT 1 COMMENT '是否可见: 0-隐藏 1-显示',
  status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ============================================================
-- 2. 角色表
-- ============================================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
  role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
  role_key VARCHAR(50) NOT NULL COMMENT '角色标识',
  description VARCHAR(200) DEFAULT '' COMMENT '角色描述',
  status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================================
-- 3. 角色菜单关联表
-- ============================================================
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  menu_id BIGINT NOT NULL COMMENT '菜单ID'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ============================================================
-- 4. 用户表
-- ============================================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(100) NOT NULL COMMENT '密码',
  real_name VARCHAR(50) DEFAULT '' COMMENT '真实姓名',
  phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
  email VARCHAR(100) DEFAULT '' COMMENT '邮箱',
  avatar VARCHAR(500) DEFAULT '' COMMENT '头像路径',
  role_id BIGINT DEFAULT NULL COMMENT '角色ID',
  status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 5. 食品分类表
-- ============================================================
DROP TABLE IF EXISTS food_category;
CREATE TABLE food_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
  name VARCHAR(50) NOT NULL COMMENT '分类名称',
  image VARCHAR(500) DEFAULT '' COMMENT '分类图片',
  description VARCHAR(200) DEFAULT '' COMMENT '分类描述',
  sort_order INT DEFAULT 0 COMMENT '排序',
  status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食品分类表';

-- ============================================================
-- 6. 食品信息表
-- ============================================================
DROP TABLE IF EXISTS food_info;
CREATE TABLE food_info (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '食品ID',
  name VARCHAR(100) NOT NULL COMMENT '食品名称',
  category_id BIGINT NOT NULL COMMENT '分类ID',
  brand VARCHAR(100) DEFAULT '' COMMENT '品牌',
  specification VARCHAR(100) DEFAULT '' COMMENT '规格',
  unit VARCHAR(20) DEFAULT '' COMMENT '单位',
  price DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
  shelf_life INT DEFAULT 0 COMMENT '保质期(天)',
  image VARCHAR(500) DEFAULT '' COMMENT '食品图片',
  description VARCHAR(500) DEFAULT '' COMMENT '食品描述',
  enterprise_id BIGINT DEFAULT NULL COMMENT '所属企业用户ID',
  status TINYINT DEFAULT 1 COMMENT '状态: 0-下架 1-正常',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食品信息表';

-- ============================================================
-- 7. 食品库存表
-- ============================================================
DROP TABLE IF EXISTS food_stock;
CREATE TABLE food_stock (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '库存ID',
  food_id BIGINT NOT NULL COMMENT '食品ID',
  batch_no VARCHAR(50) DEFAULT '' COMMENT '批次号',
  quantity INT DEFAULT 0 COMMENT '库存数量',
  production_date DATE NOT NULL COMMENT '生产日期',
  expiry_date DATE NOT NULL COMMENT '过期日期',
  warning_days INT DEFAULT 30 COMMENT '预警天数',
  warning_status TINYINT DEFAULT 0 COMMENT '预警状态: 0-正常 1-临期 2-已过期',
  user_id BIGINT DEFAULT NULL COMMENT '所属用户ID(企业/商户)',
  status TINYINT DEFAULT 1 COMMENT '状态: 0-已处理 1-在库',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='食品库存表';

-- ============================================================
-- 8. 库存操作记录表
-- ============================================================
DROP TABLE IF EXISTS stock_record;
CREATE TABLE stock_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
  food_id BIGINT NOT NULL COMMENT '食品ID',
  stock_id BIGINT DEFAULT NULL COMMENT '库存ID',
  record_type TINYINT NOT NULL COMMENT '操作类型: 1-入库 2-出库 3-盘点',
  quantity INT DEFAULT 0 COMMENT '操作数量',
  remark VARCHAR(500) DEFAULT '' COMMENT '备注',
  user_id BIGINT DEFAULT NULL COMMENT '操作人ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存操作记录表';

-- ============================================================
-- 9. 临期处理记录表
-- ============================================================
DROP TABLE IF EXISTS expiry_handle;
CREATE TABLE expiry_handle (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '处理ID',
  stock_id BIGINT NOT NULL COMMENT '库存ID',
  food_id BIGINT NOT NULL COMMENT '食品ID',
  handle_type VARCHAR(20) NOT NULL COMMENT '处理方式: discount-打折 remove-下架 destroy-销毁 donate-捐赠',
  handle_quantity INT DEFAULT 0 COMMENT '处理数量',
  handle_date DATE NOT NULL COMMENT '处理日期',
  remark VARCHAR(500) DEFAULT '' COMMENT '备注说明',
  user_id BIGINT DEFAULT NULL COMMENT '处理人ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='临期处理记录表';

-- ============================================================
-- 10. 监管检查记录表
-- ============================================================
DROP TABLE IF EXISTS supervision_record;
CREATE TABLE supervision_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
  target_user_id BIGINT NOT NULL COMMENT '被检查企业/商户用户ID',
  check_date DATE NOT NULL COMMENT '检查日期',
  check_type VARCHAR(50) DEFAULT '' COMMENT '检查类型',
  check_result VARCHAR(20) DEFAULT '' COMMENT '检查结果: pass-合格 fail-不合格 rectify-需整改',
  problem_desc VARCHAR(1000) DEFAULT '' COMMENT '问题描述',
  rectify_status TINYINT DEFAULT 0 COMMENT '整改状态: 0-无需整改 1-待整改 2-整改中 3-已整改',
  rectify_deadline DATE DEFAULT NULL COMMENT '整改截止日期',
  rectify_result VARCHAR(500) DEFAULT '' COMMENT '整改结果',
  supervisor_id BIGINT DEFAULT NULL COMMENT '检查人员ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='监管检查记录表';

-- ============================================================
-- 10.5 整改通知表
-- ============================================================
DROP TABLE IF EXISTS rectification_notice;
CREATE TABLE rectification_notice (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
  record_id BIGINT DEFAULT NULL COMMENT '关联的监管检查记录ID',
  target_user_id BIGINT NOT NULL COMMENT '被通知的企业/商户用户ID',
  supervisor_id BIGINT NOT NULL COMMENT '监管人员用户ID',
  title VARCHAR(200) NOT NULL COMMENT '通知标题',
  content VARCHAR(2000) DEFAULT '' COMMENT '整改内容/问题描述',
  requirement VARCHAR(1000) DEFAULT '' COMMENT '整改要求',
  deadline DATE DEFAULT NULL COMMENT '整改截止日期',
  status TINYINT DEFAULT 0 COMMENT '状态: 0-待整改 1-已提交整改 2-整改通过 3-整改驳回',
  rectify_reply VARCHAR(2000) DEFAULT '' COMMENT '企业/商户整改说明',
  rectify_image VARCHAR(500) DEFAULT '' COMMENT '整改凭证图片',
  rectify_time DATETIME DEFAULT NULL COMMENT '提交整改时间',
  review_comment VARCHAR(500) DEFAULT '' COMMENT '监管员审核意见',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='整改通知表';

-- ============================================================
-- 11. 投诉反馈表
-- ============================================================
DROP TABLE IF EXISTS complaint;
CREATE TABLE complaint (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '投诉ID',
  title VARCHAR(200) NOT NULL COMMENT '投诉标题',
  content TEXT NOT NULL COMMENT '投诉内容',
  image VARCHAR(500) DEFAULT '' COMMENT '凭证图片',
  complaint_type VARCHAR(50) DEFAULT '' COMMENT '投诉类型',
  status TINYINT DEFAULT 0 COMMENT '状态: 0-待处理 1-处理中 2-已处理 3-已驳回',
  reply VARCHAR(1000) DEFAULT '' COMMENT '处理回复',
  user_id BIGINT NOT NULL COMMENT '投诉人ID',
  handler_id BIGINT DEFAULT NULL COMMENT '处理人ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投诉反馈表';

-- ============================================================
-- 12. 公告表
-- ============================================================
DROP TABLE IF EXISTS notice;
CREATE TABLE notice (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
  title VARCHAR(200) NOT NULL COMMENT '公告标题',
  content TEXT NOT NULL COMMENT '公告内容',
  notice_type VARCHAR(50) DEFAULT '' COMMENT '公告类型',
  status TINYINT DEFAULT 1 COMMENT '状态: 0-草稿 1-已发布',
  publisher_id BIGINT DEFAULT NULL COMMENT '发布人ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 角色数据
INSERT INTO sys_role (id, role_name, role_key, description, create_time) VALUES
(1, '管理员', 'admin', '系统管理员，拥有全部权限', '2025-01-05 09:00:00'),
(2, '监管人员', 'supervisor', '监管部门工作人员', '2025-01-05 09:00:00'),
(3, '食品企业', 'enterprise', '食品生产供应企业', '2025-01-05 09:00:00'),
(4, '商户', 'merchant', '食品销售商户', '2025-01-05 09:00:00'),
(5, '消费者', 'consumer', '普通消费者', '2025-01-05 09:00:00');

-- 菜单数据
INSERT INTO sys_menu (id, parent_id, name, path, component, icon, sort_order, menu_type, visible) VALUES
(1,  0, '首页',       '/home',       'Home',              'HomeFilled',     1,  2, 1),
(2,  0, '系统管理',   '/system',     '',                  'Setting',        2,  1, 1),
(3,  2, '用户管理',   '/system/user','system/User',       'User',           1,  2, 1),
(4,  2, '角色管理',   '/system/role','system/Role',       'UserFilled',     2,  2, 1),
(5,  2, '菜单管理',   '/system/menu','system/Menu',       'Menu',           3,  2, 1),
(6,  0, '食品管理',   '/food',       '',                  'Dish',           3,  1, 1),
(7,  6, '食品分类',   '/food/category','food/Category',   'Files',          1,  2, 1),
(8,  6, '食品信息',   '/food/info',  'food/FoodInfo',     'Document',       2,  2, 1),
(9,  0, '库存管理',   '/stock',      '',                  'Box',            4,  1, 1),
(10, 9, '库存列表',   '/stock/list', 'stock/StockList',   'List',           1,  2, 1),
(11, 9, '库存记录',   '/stock/record','stock/StockRecord','Tickets',        2,  2, 1),
(12, 0, '临期预警',   '/warning',    '',                  'WarningFilled',  5,  1, 1),
(13,12, '预警列表',   '/warning/list','warning/WarningList','Bell',         1,  2, 1),
(14,12, '处理记录',   '/warning/handle','warning/HandleRecord','Finished',  2,  2, 1),
(15, 0, '监管检查',   '/supervision','',                  'View',           6,  1, 1),
(16,15, '检查记录',   '/supervision/record','supervision/Record','Search',  1,  2, 1),
(21,15, '整改通知',   '/supervision/rectification','supervision/Rectification','EditPen', 2, 2, 1),
(17, 0, '投诉反馈',   '/complaint',  '',                  'ChatDotSquare',  7,  1, 1),
(18,17, '投诉列表',   '/complaint/list','complaint/ComplaintList','ChatLineSquare', 1, 2, 1),
(19, 0, '公告管理',   '/notice',     '',                  'Bell',           8,  1, 1),
(20,19, '公告列表',   '/notice/list','notice/NoticeList', 'Notebook',       1,  2, 1);

-- 角色菜单关联 - 管理员拥有所有菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,21),(1,17),(1,18),(1,19),(1,20);

-- 监管人员菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2,1),(2,6),(2,7),(2,8),(2,12),(2,13),(2,14),(2,15),(2,16),(2,21),(2,17),(2,18),(2,19),(2,20);

-- 食品企业菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3,1),(3,6),(3,7),(3,8),(3,9),(3,10),(3,11),(3,12),(3,13),(3,14),(3,15),(3,21),(3,19),(3,20);

-- 商户菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(4,1),(4,6),(4,8),(4,9),(4,10),(4,11),(4,12),(4,13),(4,14),(4,15),(4,21),(4,19),(4,20);

-- 消费者菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(5,1),(5,6),(5,8),(5,17),(5,18),(5,19),(5,20);

-- 用户数据 (密码均为123456的MD5: e10adc3949ba59abbe56e057f20f883e)
INSERT INTO sys_user (id, username, password, real_name, phone, email, role_id, status, create_time) VALUES
(1, 'admin',      'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800000001', 'admin@food.com',     1, 1, '2025-01-05 08:30:00'),
(2, 'supervisor1','e10adc3949ba59abbe56e057f20f883e', '张明',       '13800000002', 'zhangming@food.com', 2, 1, '2025-01-10 09:15:00'),
(3, 'supervisor2','e10adc3949ba59abbe56e057f20f883e', '李华',       '13800000003', 'lihua@food.com',     2, 1, '2025-01-15 10:20:00'),
(4, 'enterprise1','e10adc3949ba59abbe56e057f20f883e', '王伟食品',   '13800000004', 'wangwei@food.com',   3, 1, '2025-01-20 14:30:00'),
(5, 'enterprise2','e10adc3949ba59abbe56e057f20f883e', '绿源食品',   '13800000005', 'lvyuan@food.com',    3, 1, '2025-02-01 11:00:00'),
(6, 'merchant1',  'e10adc3949ba59abbe56e057f20f883e', '张记超市',   '13800000006', 'zhangji@food.com',   4, 1, '2025-02-05 09:45:00'),
(7, 'merchant2',  'e10adc3949ba59abbe56e057f20f883e', '百味便利',   '13800000007', 'baiwei@food.com',    4, 1, '2025-02-10 16:20:00'),
(8, 'consumer1',  'e10adc3949ba59abbe56e057f20f883e', '赵小明',     '13800000008', 'zhaoxm@food.com',    5, 1, '2025-02-15 13:10:00'),
(9, 'consumer2',  'e10adc3949ba59abbe56e057f20f883e', '钱小红',     '13800000009', 'qianxh@food.com',    5, 1, '2025-02-20 10:50:00'),
(10,'consumer3',  'e10adc3949ba59abbe56e057f20f883e', '孙小兰',     '13800000010', 'sunxl@food.com',     5, 1, '2025-03-01 08:00:00');

-- 食品分类数据
INSERT INTO food_category (id, name, description, sort_order, status, create_time) VALUES
(1, '乳制品',   '牛奶、酸奶、奶酪等乳制品', 1, 1, '2025-01-10 09:00:00'),
(2, '面包糕点', '面包、蛋糕、饼干等烘焙食品', 2, 1, '2025-01-10 09:05:00'),
(3, '饮料',     '果汁、碳酸饮料、茶饮料等', 3, 1, '2025-01-10 09:10:00'),
(4, '方便食品', '方便面、速冻食品等', 4, 1, '2025-01-10 09:15:00'),
(5, '罐头食品', '水果罐头、肉类罐头等', 5, 1, '2025-01-10 09:20:00'),
(6, '休闲零食', '薯片、坚果、糖果等', 6, 1, '2025-01-10 09:25:00'),
(7, '调味品',   '酱油、醋、食用油等', 7, 1, '2025-01-15 10:00:00'),
(8, '肉制品',   '火腿肠、腊肉、肉松等', 8, 1, '2025-01-15 10:05:00');

-- 食品信息数据
INSERT INTO food_info (id, name, category_id, brand, specification, unit, price, shelf_life, description, enterprise_id, status, create_time) VALUES
(1,  '纯牛奶',       1, '蒙牛',   '250ml/盒',    '盒',  3.50,  180, '全脂纯牛奶，营养丰富',          4, 1, '2025-01-20 10:00:00'),
(2,  '原味酸奶',     1, '伊利',   '200g/杯',     '杯',  5.00,  21,  '原味发酵乳，口感醇厚',          4, 1, '2025-01-22 11:00:00'),
(3,  '全麦面包',     2, '桃李',   '400g/袋',     '袋',  8.90,  7,   '全麦粗粮面包，健康选择',        4, 1, '2025-01-25 09:30:00'),
(4,  '蛋黄派',       2, '达利园', '625g/箱',     '箱',  15.90, 270, '注心蛋黄派，松软可口',          5, 1, '2025-02-01 14:00:00'),
(5,  '橙汁',         3, '汇源',   '1L/瓶',       '瓶',  9.90,  365, '100%纯橙汁，无添加',           5, 1, '2025-02-03 10:20:00'),
(6,  '绿茶饮料',     3, '康师傅', '500ml/瓶',    '瓶',  3.00,  365, '经典绿茶，清新茶香',           5, 1, '2025-02-05 11:10:00'),
(7,  '老坛酸菜面',   4, '统一',   '121g/桶',     '桶',  5.50,  180, '经典酸菜口味方便面',           4, 1, '2025-02-08 13:40:00'),
(8,  '速冻水饺',     4, '三全',   '500g/袋',     '袋',  16.80, 365, '猪肉白菜水饺，手工品质',        4, 1, '2025-02-10 09:00:00'),
(9,  '黄桃罐头',     5, '林家铺子','425g/罐',    '罐',  12.50, 730, '糖水黄桃罐头，果肉饱满',        5, 1, '2025-02-12 15:30:00'),
(10, '午餐肉罐头',   5, '梅林',   '340g/罐',     '罐',  18.00, 730, '经典午餐肉，开罐即食',         5, 1, '2025-02-15 10:45:00'),
(11, '原味薯片',     6, '乐事',   '75g/袋',      '袋',  7.90,  270, '薄脆薯片，经典原味',           4, 1, '2025-02-18 14:20:00'),
(12, '每日坚果',     6, '沃隆',   '25g*30包',    '盒',  89.00, 180, '混合坚果，每日一包',           5, 1, '2025-02-20 09:30:00'),
(13, '生抽酱油',     7, '海天',   '500ml/瓶',    '瓶',  8.50,  730, '特级生抽，鲜味调味',           4, 1, '2025-02-22 11:00:00'),
(14, '食用花生油',   7, '鲁花',   '1.8L/桶',     '桶',  59.90, 540, '压榨一级花生油',              5, 1, '2025-02-25 10:15:00'),
(15, '火腿肠',       8, '双汇',   '30g*10支',    '包',  12.00, 180, '王中王火腿肠，经典美味',        4, 1, '2025-03-01 08:30:00');

-- 库存数据 (部分设置为临期/过期以产生预警)
INSERT INTO food_stock (id, food_id, batch_no, quantity, production_date, expiry_date, warning_days, warning_status, user_id, status, create_time) VALUES
(1,  1,  'ML20250101', 200, '2025-01-01', '2025-06-30', 30, 0, 4, 1, '2025-01-20 10:30:00'),
(2,  2,  'YG20250210', 50,  '2025-02-10', '2025-03-03', 7,  2, 4, 1, '2025-02-10 11:00:00'),
(3,  3,  'MB20250305', 80,  '2025-03-05', '2025-03-12', 3,  1, 6, 1, '2025-03-05 09:00:00'),
(4,  4,  'DL20241201', 150, '2024-12-01', '2025-08-28', 30, 0, 5, 1, '2025-01-05 14:00:00'),
(5,  5,  'HY20240801', 100, '2024-08-01', '2025-08-01', 30, 0, 5, 1, '2025-02-03 10:30:00'),
(6,  6,  'KS20241101', 300, '2024-11-01', '2025-11-01', 30, 0, 5, 1, '2025-02-05 11:20:00'),
(7,  7,  'TY20250101', 120, '2025-01-01', '2025-06-30', 30, 0, 4, 1, '2025-02-08 14:00:00'),
(8,  8,  'SQ20240601', 60,  '2024-06-01', '2025-06-01', 30, 0, 4, 1, '2025-02-10 09:30:00'),
(9,  9,  'LJ20240101', 80,  '2024-01-01', '2025-12-31', 60, 0, 5, 1, '2025-02-12 15:45:00'),
(10, 10, 'ML20240301', 45,  '2024-03-01', '2026-03-01', 60, 0, 5, 1, '2025-02-15 11:00:00'),
(11, 11, 'LS20250101', 200, '2025-01-01', '2025-09-28', 30, 0, 6, 1, '2025-02-18 14:30:00'),
(12, 12, 'WL20250101', 100, '2025-01-01', '2025-06-30', 30, 0, 7, 1, '2025-02-20 09:45:00'),
(13, 13, 'HT20240601', 150, '2024-06-01', '2026-06-01', 60, 0, 4, 1, '2025-02-22 11:15:00'),
(14, 14, 'LH20241001', 30,  '2024-10-01', '2026-03-25', 60, 1, 5, 1, '2025-02-25 10:30:00'),
(15, 15, 'SH20250201', 180, '2025-02-01', '2025-07-31', 30, 0, 6, 1, '2025-03-01 08:45:00'),
(16, 1,  'ML20241001', 30,  '2024-10-01', '2025-03-30', 30, 1, 6, 1, '2025-01-25 10:00:00'),
(17, 2,  'YG20250220', 40,  '2025-02-20', '2025-03-13', 7,  1, 7, 1, '2025-02-20 15:00:00'),
(18, 3,  'MB20250301', 60,  '2025-03-01', '2025-03-08', 3,  2, 7, 1, '2025-03-01 09:00:00');

-- 库存操作记录
INSERT INTO stock_record (food_id, stock_id, record_type, quantity, remark, user_id, create_time) VALUES
(1,  1,  1, 200, '首批入库',         4, '2025-01-20 10:30:00'),
(2,  2,  1, 80,  '入库',             4, '2025-02-10 11:00:00'),
(2,  2,  2, 30,  '门店调拨出库',     4, '2025-02-15 14:00:00'),
(3,  3,  1, 100, '新鲜面包入库',     6, '2025-03-05 09:00:00'),
(3,  3,  2, 20,  '销售出库',         6, '2025-03-06 10:30:00'),
(4,  4,  1, 150, '批量入库',         5, '2025-01-05 14:00:00'),
(5,  5,  1, 100, '入库',             5, '2025-02-03 10:30:00'),
(7,  7,  1, 120, '入库',             4, '2025-02-08 14:00:00'),
(11, 11, 1, 200, '入库',             6, '2025-02-18 14:30:00'),
(15, 15, 1, 180, '新品入库',         6, '2025-03-01 08:45:00'),
(1,  16, 1, 30,  '补货入库',         6, '2025-01-25 10:00:00'),
(1,  1,  3, 200, '月度盘点，数量正确', 4, '2025-02-28 17:00:00');

-- 临期处理记录
INSERT INTO expiry_handle (stock_id, food_id, handle_type, handle_quantity, handle_date, remark, user_id, create_time) VALUES
(2,  2,  'discount', 20, '2025-03-01', '临期酸奶7折促销',          4, '2025-03-01 09:00:00'),
(2,  2,  'donate',   10, '2025-03-02', '捐赠至社区食物银行',       4, '2025-03-02 10:00:00'),
(3,  3,  'discount', 30, '2025-03-09', '临期面包5折处理',          6, '2025-03-09 08:00:00'),
(3,  3,  'remove',   20, '2025-03-10', '过期面包下架',             6, '2025-03-10 09:00:00'),
(18, 3,  'destroy',  60, '2025-03-09', '过期面包统一销毁',         7, '2025-03-09 14:00:00');

-- 监管检查记录
INSERT INTO supervision_record (target_user_id, check_date, check_type, check_result, problem_desc, rectify_status, rectify_deadline, rectify_result, supervisor_id, create_time) VALUES
(4, '2025-02-01', '日常检查',   'pass',    '仓储条件良好，食品标签规范',                     0, NULL,         '', 2, '2025-02-01 10:00:00'),
(5, '2025-02-10', '专项检查',   'rectify', '部分临期食品未及时标注提醒',                     2, '2025-02-25', '', 2, '2025-02-10 14:30:00'),
(6, '2025-02-15', '日常检查',   'pass',    '门店整洁，食品陈列规范',                         0, NULL,         '', 3, '2025-02-15 09:20:00'),
(7, '2025-02-20', '投诉核查',   'fail',    '发现过期食品仍在货架销售，共3种5件',             1, '2025-03-05', '', 3, '2025-02-20 15:40:00'),
(4, '2025-03-01', '复查',       'pass',    '上次检查问题已整改完毕',                         0, NULL,         '', 2, '2025-03-01 10:00:00'),
(5, '2025-03-05', '日常检查',   'rectify', '临期食品专区标识不够醒目',                       3, '2025-03-15', '已更换醒目标识牌', 2, '2025-03-05 11:00:00'),
(6, '2025-03-08', '专项检查',   'pass',    '临期食品管理制度完善，处理记录完整',             0, NULL,         '', 3, '2025-03-08 14:00:00');

-- 整改通知数据
INSERT INTO rectification_notice (record_id, target_user_id, supervisor_id, title, content, requirement, deadline, status, rectify_reply, rectify_image, rectify_time, review_comment, create_time) VALUES
(2, 5, 2, '关于临期食品标注问题的整改通知', '在2025年2月10日的专项检查中，发现贵单位部分临期食品未及时标注提醒，不符合《食品安全法》相关规定。', '1. 立即对所有临期食品加贴醒目标识\n2. 建立临期食品每日巡检制度\n3. 提交整改报告及现场照片', '2025-02-25', 2, '已完成全部整改：1.所有临期食品已加贴黄色醒目标识 2.已制定每日巡检制度并执行 3.附现场整改照片', '', '2025-02-20 14:00:00', '整改到位，检查合格', '2025-02-10 15:00:00'),
(4, 7, 3, '关于销售过期食品的整改通知', '在2025年2月20日的投诉核查中，发现贵店仍在货架销售过期食品共3种5件，性质严重。', '1. 立即下架所有过期食品并销毁\n2. 建立食品保质期台账\n3. 安排员工参加食品安全培训\n4. 提交整改方案和完成情况报告', '2025-03-05', 0, '', '', NULL, '', '2025-02-20 16:00:00'),
(6, 5, 2, '关于临期专区标识不醒目的整改通知', '在2025年3月5日的日常检查中，发现贵单位临期食品专区标识不够醒目，影响消费者识别。', '1. 更换更大尺寸的临期食品专区标识牌\n2. 使用红色或黄色醒目标识\n3. 确保标识在2米外可清晰辨认', '2025-03-15', 1, '已更换为红色大号标识牌（60x40cm），从3米外可清晰辨认，附整改前后对比照片', '', '2025-03-10 09:00:00', '', '2025-03-05 12:00:00');

-- 投诉反馈数据
INSERT INTO complaint (title, content, complaint_type, status, reply, user_id, handler_id, create_time, update_time) VALUES
('购买到过期酸奶',     '在百味便利店购买的酸奶已过保质期，生产日期为2025年2月10日，保质期21天，购买日期3月5日', '食品过期', 2, '已核实情况，已对该商户进行整改通知，并对消费者进行赔偿处理', 8,  2, '2025-03-05 18:30:00', '2025-03-06 10:00:00'),
('食品标签信息模糊',   '购买的罐头食品标签上生产日期印刷模糊，无法辨认', '标签问题', 1, '', 9,  3, '2025-03-06 14:20:00', '2025-03-06 14:20:00'),
('临期食品未标注',     '在张记超市发现部分临期食品未设置临期标识，消费者难以区分', '监管问题', 2, '已安排监管人员前往核查，商户已完成整改', 10, 2, '2025-03-07 09:10:00', '2025-03-08 11:00:00'),
('食品质量问题',       '购买的面包口感异常，怀疑存在质量问题', '质量问题', 0, '', 8, NULL, '2025-03-09 16:45:00', '2025-03-09 16:45:00'),
('价格欺诈投诉',       '某商户将临期食品以正常价格售卖，未告知消费者食品临近保质期', '价格问题', 0, '', 9, NULL, '2025-03-10 08:30:00', '2025-03-10 08:30:00');

-- 公告数据
INSERT INTO notice (title, content, notice_type, status, publisher_id, create_time) VALUES
('关于加强临期食品管理的通知', '各食品经营单位：\n\n为保障消费者权益，规范临期食品管理，现就加强临期食品管理有关事项通知如下：\n\n一、各经营单位应建立临期食品管理制度，设立临期食品专区。\n二、临期食品应明确标注"临期"标识，标明到期日期。\n三、严禁销售过期食品，违者将依法处理。\n\n请各单位认真执行。', '监管通知', 1, 1, '2025-01-15 09:00:00'),
('2025年第一季度食品安全检查计划', '根据年度工作安排，现发布第一季度食品安全检查计划：\n\n一月：重点检查乳制品、面包糕点类食品保质期管理\n二月：春节前食品安全专项检查\n三月：临期食品专项整治行动\n\n请各经营单位做好迎检准备。', '工作计划', 1, 2, '2025-01-20 10:30:00'),
('临期食品优惠处理指导意见', '为减少食品浪费，鼓励各经营单位对临期食品采取合理的促销措施：\n\n1. 保质期剩余1/3时，建议打8折销售\n2. 保质期剩余1/4时，建议打5-7折销售\n3. 过期食品必须立即下架销毁，不得继续销售\n\n各单位可根据实际情况灵活执行。', '指导意见', 1, 2, '2025-02-05 14:00:00'),
('食品安全法规培训通知', '定于2025年3月15日上午9:00在市食品监管中心三楼会议室举办食品安全法规培训，请各食品经营单位负责人准时参加。\n\n培训内容：\n1. 临期食品管理法规解读\n2. 食品安全责任制度\n3. 投诉处理流程规范', '培训通知', 1, 1, '2025-03-01 08:00:00'),
('关于临期食品电子化监管系统上线的通知', '为提升临期食品监管效率，本平台正式上线运行。请各经营单位及时注册并录入食品信息和库存数据。\n\n系统功能包括：食品信息管理、库存监控、临期预警、监管检查记录等。如有使用问题请联系技术支持。', '系统通知', 1, 1, '2025-03-05 09:00:00');
