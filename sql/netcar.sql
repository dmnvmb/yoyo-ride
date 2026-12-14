-- ============================================================
--  网约车平台数据库 netcar
--  MySQL 5.5+ / InnoDB / utf8
-- ============================================================
DROP DATABASE IF EXISTS netcar;
CREATE DATABASE netcar DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;
USE netcar;

-- ------------------------------------------------------------
-- 1. 管理员表
-- ------------------------------------------------------------
CREATE TABLE t_admin (
  id          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '管理员编号',
  username    VARCHAR(32)  NOT NULL COMMENT '登录账号',
  password    VARCHAR(64)  NOT NULL COMMENT '登录密码（MD5）',
  real_name   VARCHAR(32)  NOT NULL COMMENT '真实姓名',
  phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
  role        VARCHAR(16)  NOT NULL DEFAULT 'admin' COMMENT '角色：admin/super',
  create_time DATETIME     DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_admin_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='管理员信息表';

-- ------------------------------------------------------------
-- 2. 乘客表
-- ------------------------------------------------------------
CREATE TABLE t_passenger (
  id          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '乘客编号',
  phone       VARCHAR(20)  NOT NULL COMMENT '手机号（登录账号）',
  password    VARCHAR(64)  NOT NULL COMMENT '登录密码（MD5）',
  nickname    VARCHAR(32)  NOT NULL COMMENT '昵称',
  real_name   VARCHAR(32)  DEFAULT NULL COMMENT '真实姓名',
  gender      TINYINT      NOT NULL DEFAULT 1 COMMENT '性别：1男 2女',
  avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
  balance     DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0冻结',
  create_time DATETIME     DEFAULT NULL COMMENT '注册时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_passenger_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='乘客信息表';

-- ------------------------------------------------------------
-- 3. 司机表
-- ------------------------------------------------------------
CREATE TABLE t_driver (
  id           INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '司机编号',
  phone        VARCHAR(20)  NOT NULL COMMENT '手机号（登录账号）',
  password     VARCHAR(64)  NOT NULL COMMENT '登录密码（MD5）',
  real_name    VARCHAR(32)  NOT NULL COMMENT '真实姓名',
  gender       TINYINT      NOT NULL DEFAULT 1 COMMENT '性别：1男 2女',
  id_card      VARCHAR(32)  DEFAULT NULL COMMENT '身份证号',
  license_no   VARCHAR(32)  DEFAULT NULL COMMENT '驾驶证号',
  avatar       VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
  balance      DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '司机账户余额',
  rating       DECIMAL(2,1) NOT NULL DEFAULT 5.0 COMMENT '服务评分（1.0-5.0）',
  total_orders INT          NOT NULL DEFAULT 0 COMMENT '累计完成订单数',
  online       TINYINT      NOT NULL DEFAULT 0 COMMENT '出车状态：1出车 0收车',
  status       TINYINT      NOT NULL DEFAULT 0 COMMENT '审核状态：0待审核 1已通过 2已驳回 3已封禁',
  audit_remark VARCHAR(255) DEFAULT NULL COMMENT '审核意见',
  create_time  DATETIME     DEFAULT NULL COMMENT '注册时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_driver_phone (phone),
  KEY idx_driver_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='司机信息表';

-- ------------------------------------------------------------
-- 4. 车辆表
-- ------------------------------------------------------------
CREATE TABLE t_vehicle (
  id          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '车辆编号',
  driver_id   INT UNSIGNED NOT NULL COMMENT '所属司机编号',
  plate_no    VARCHAR(16)  NOT NULL COMMENT '车牌号',
  brand       VARCHAR(32)  DEFAULT NULL COMMENT '品牌',
  model       VARCHAR(32)  DEFAULT NULL COMMENT '车型名称',
  color       VARCHAR(16)  DEFAULT NULL COMMENT '车身颜色',
  car_type_id INT UNSIGNED NOT NULL COMMENT '车型等级编号',
  seat_num    TINYINT      NOT NULL DEFAULT 5 COMMENT '核载人数',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1正常 0停用',
  create_time DATETIME     DEFAULT NULL COMMENT '登记时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_vehicle_plate (plate_no),
  KEY idx_vehicle_driver (driver_id),
  KEY idx_vehicle_cartype (car_type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='车辆信息表';

-- ------------------------------------------------------------
-- 5. 车型等级与计价表
-- ------------------------------------------------------------
CREATE TABLE t_car_type (
  id            INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '车型编号',
  name          VARCHAR(32)  NOT NULL COMMENT '车型名称',
  icon          VARCHAR(32)  DEFAULT NULL COMMENT '图标标识',
  base_price    DECIMAL(8,2) NOT NULL DEFAULT 0.00 COMMENT '起步价（元）',
  base_km       DECIMAL(5,2) NOT NULL DEFAULT 3.00 COMMENT '起步里程（公里）',
  price_per_km  DECIMAL(8,2) NOT NULL DEFAULT 0.00 COMMENT '里程单价（元/公里）',
  price_per_min DECIMAL(8,2) NOT NULL DEFAULT 0.00 COMMENT '时长单价（元/分钟）',
  night_rate    DECIMAL(4,2) NOT NULL DEFAULT 1.00 COMMENT '夜间加价系数',
  description   VARCHAR(255) DEFAULT NULL COMMENT '车型说明',
  sort          INT          NOT NULL DEFAULT 0 COMMENT '排序号',
  status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='车型等级与计价规则表';

-- ------------------------------------------------------------
-- 6. 订单表
-- ------------------------------------------------------------
CREATE TABLE t_order (
  id             INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '订单编号',
  order_no       VARCHAR(32)  NOT NULL COMMENT '订单号',
  passenger_id   INT UNSIGNED NOT NULL COMMENT '乘客编号',
  driver_id      INT UNSIGNED DEFAULT NULL COMMENT '司机编号',
  car_type_id    INT UNSIGNED NOT NULL COMMENT '车型编号',
  start_addr     VARCHAR(128) NOT NULL COMMENT '起点地址',
  start_lng      DECIMAL(10,6) DEFAULT NULL COMMENT '起点经度',
  start_lat      DECIMAL(10,6) DEFAULT NULL COMMENT '起点纬度',
  end_addr       VARCHAR(128) NOT NULL COMMENT '终点地址',
  end_lng        DECIMAL(10,6) DEFAULT NULL COMMENT '终点经度',
  end_lat        DECIMAL(10,6) DEFAULT NULL COMMENT '终点纬度',
  distance       DECIMAL(6,2) NOT NULL DEFAULT 0.00 COMMENT '预估里程（公里）',
  duration       INT          NOT NULL DEFAULT 0 COMMENT '预估时长（分钟）',
  estimated_price DECIMAL(8,2) NOT NULL DEFAULT 0.00 COMMENT '预估费用',
  actual_price   DECIMAL(8,2) DEFAULT NULL COMMENT '实付费用',
  status         TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0待接单 1已接单 2行程中 3已完成 4已取消',
  pay_status     TINYINT      NOT NULL DEFAULT 0 COMMENT '支付状态：0未支付 1已支付 2已退款',
  eval_status    TINYINT      NOT NULL DEFAULT 0 COMMENT '评价状态：0未评价 1已评价',
  cancel_reason  VARCHAR(128) DEFAULT NULL COMMENT '取消原因',
  create_time    DATETIME     NOT NULL COMMENT '下单时间',
  accept_time    DATETIME     DEFAULT NULL COMMENT '接单时间',
  start_time     DATETIME     DEFAULT NULL COMMENT '上车时间',
  finish_time    DATETIME     DEFAULT NULL COMMENT '完成时间',
  cancel_time    DATETIME     DEFAULT NULL COMMENT '取消时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_order_passenger (passenger_id),
  KEY idx_order_driver (driver_id),
  KEY idx_order_status (status),
  KEY idx_order_create (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='订单信息表';

-- ------------------------------------------------------------
-- 7. 评价表
-- ------------------------------------------------------------
CREATE TABLE t_evaluation (
  id           INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '评价编号',
  order_id     INT UNSIGNED NOT NULL COMMENT '订单编号',
  passenger_id INT UNSIGNED NOT NULL COMMENT '乘客编号',
  driver_id    INT UNSIGNED NOT NULL COMMENT '司机编号',
  score        TINYINT      NOT NULL DEFAULT 5 COMMENT '评分（1-5星）',
  tag          VARCHAR(64)  DEFAULT NULL COMMENT '评价标签',
  content      VARCHAR(255) DEFAULT NULL COMMENT '评价内容',
  create_time  DATETIME     DEFAULT NULL COMMENT '评价时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_eval_order (order_id),
  KEY idx_eval_driver (driver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='订单评价表';

-- ------------------------------------------------------------
-- 8. 投诉表
-- ------------------------------------------------------------
CREATE TABLE t_complaint (
  id           INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '投诉编号',
  order_id     INT UNSIGNED DEFAULT NULL COMMENT '关联订单编号',
  passenger_id INT UNSIGNED NOT NULL COMMENT '投诉人（乘客）编号',
  driver_id    INT UNSIGNED DEFAULT NULL COMMENT '被投诉司机编号',
  type         VARCHAR(32)  NOT NULL COMMENT '投诉类型',
  content      VARCHAR(500) NOT NULL COMMENT '投诉内容',
  status       TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0待处理 1处理中 2已处理',
  reply        VARCHAR(500) DEFAULT NULL COMMENT '处理回复',
  reply_time   DATETIME     DEFAULT NULL COMMENT '回复时间',
  create_time  DATETIME     DEFAULT NULL COMMENT '投诉时间',
  PRIMARY KEY (id),
  KEY idx_complaint_passenger (passenger_id),
  KEY idx_complaint_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='投诉建议表';

-- ------------------------------------------------------------
-- 9. 钱包流水表
-- ------------------------------------------------------------
CREATE TABLE t_wallet_record (
  id            INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '流水编号',
  user_type     CHAR(1)      NOT NULL COMMENT '用户类型：P乘客 D司机',
  user_id       INT UNSIGNED NOT NULL COMMENT '用户编号',
  type          TINYINT      NOT NULL COMMENT '类型：1充值 2消费 3收入 4退款 5提现',
  amount        DECIMAL(10,2) NOT NULL COMMENT '变动金额（正为增，负为减）',
  balance_after DECIMAL(10,2) NOT NULL COMMENT '变动后余额',
  order_no      VARCHAR(32)  DEFAULT NULL COMMENT '关联订单号',
  remark        VARCHAR(128) DEFAULT NULL COMMENT '备注',
  create_time   DATETIME     DEFAULT NULL COMMENT '发生时间',
  PRIMARY KEY (id),
  KEY idx_wallet_user (user_type, user_id),
  KEY idx_wallet_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='钱包流水表';

-- ------------------------------------------------------------
-- 10. 公告表
-- ------------------------------------------------------------
CREATE TABLE t_notice (
  id          INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '公告编号',
  title       VARCHAR(128) NOT NULL COMMENT '公告标题',
  content     TEXT         NOT NULL COMMENT '公告内容',
  publisher   VARCHAR(32)  DEFAULT NULL COMMENT '发布人',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1发布 0下线',
  create_time DATETIME     DEFAULT NULL COMMENT '发布时间',
  PRIMARY KEY (id),
  KEY idx_notice_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='平台公告表';

-- ============================================================
--  初始化数据
-- ============================================================
INSERT INTO t_admin (username, password, real_name, phone, role, create_time) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13900000000', 'super', '2026-08-01 09:00:00'),
('service', 'e10adc3949ba59abbe56e057f20f883e', '客服专员', '13900000001', 'admin', '2026-08-02 09:00:00');

INSERT INTO t_car_type (name, icon, base_price, base_km, price_per_km, price_per_min, night_rate, description, sort, status) VALUES
('经济型', 'economy', 8.00, 3.00, 1.80, 0.35, 1.20, '经济实惠，日常通勤首选', 1, 1),
('舒适型', 'comfort', 12.00, 3.00, 2.40, 0.45, 1.20, '车况良好，乘坐更舒适', 2, 1),
('商务型', 'business', 20.00, 3.00, 3.60, 0.60, 1.30, '商务接待，空间宽敞', 3, 1),
('豪华型', 'luxury', 35.00, 3.00, 5.50, 0.90, 1.30, '高端车型，品质出行', 4, 1),
('拼车', 'share', 6.00, 3.00, 1.20, 0.20, 1.10, '顺路拼车，价格更低', 5, 1);

INSERT INTO t_passenger (phone, password, nickname, real_name, gender, balance, status, create_time) VALUES
('13800000001', 'e10adc3949ba59abbe56e057f20f883e', '小林同学', '林晓', 1, 268.50, 1, '2026-09-01 10:12:00'),
('13800000002', 'e10adc3949ba59abbe56e057f20f883e', '程程', '程雨欣', 2, 96.00, 1, '2026-09-03 15:40:00'),
('13800000003', 'e10adc3949ba59abbe56e057f20f883e', '老王', '王振国', 1, 12.30, 1, '2026-09-08 08:20:00'),
('13800000004', 'e10adc3949ba59abbe56e057f20f883e', '阿May', '麦嘉怡', 2, 500.00, 1, '2026-09-12 19:05:00'),
('13800000005', 'e10adc3949ba59abbe56e057f20f883e', '夜行者', '赵子豪', 1, 0.00, 0, '2026-09-15 21:30:00');

INSERT INTO t_driver (phone, password, real_name, gender, id_card, license_no, balance, rating, total_orders, online, status, audit_remark, create_time) VALUES
('13700000001', 'e10adc3949ba59abbe56e057f20f883e', '张建国', 1, '440182199001011234', '440100199001011234', 1860.40, 4.9, 1286, 1, 1, '证件齐全，审核通过', '2026-08-20 09:15:00'),
('13700000002', 'e10adc3949ba59abbe56e057f20f883e', '李红梅', 2, '440182199203052345', '440100199203052345', 942.80, 4.8, 864, 1, 1, '证件齐全，审核通过', '2026-08-22 14:30:00'),
('13700000003', 'e10adc3949ba59abbe56e057f20f883e', '陈志强', 1, '440182198807113456', '440100198807113456', 2310.60, 5.0, 2015, 0, 1, '证件齐全，审核通过', '2026-08-25 11:00:00'),
('13700000004', 'e10adc3949ba59abbe56e057f20f883e', '吴德胜', 1, '440182199509224567', '440100199509224567', 0.00, 5.0, 0, 0, 0, NULL, '2026-10-28 16:45:00'),
('13700000005', 'e10adc3949ba59abbe56e057f20f883e', '周敏', 2, '440182199112155678', '440100199112155678', 120.00, 4.6, 132, 0, 2, '驾驶证照片模糊，请重新上传', '2026-10-26 10:20:00');

INSERT INTO t_vehicle (driver_id, plate_no, brand, model, color, car_type_id, seat_num, status, create_time) VALUES
(1, '粤A·8F2K6', '大众', '朗逸', '白色', 1, 5, 1, '2026-08-20 09:20:00'),
(2, '粤A·6T9M2', '丰田', '凯美瑞', '黑色', 2, 5, 1, '2026-08-22 14:35:00'),
(3, '粤A·3Z7Q1', '别克', 'GL8', '银色', 3, 7, 1, '2026-08-25 11:05:00'),
(4, '粤A·9H4L8', '本田', '雅阁', '蓝色', 2, 5, 1, '2026-10-28 16:50:00'),
(5, '粤A·1P5R3', '日产', '轩逸', '灰色', 1, 5, 0, '2026-10-26 10:25:00');

INSERT INTO t_notice (title, content, publisher, status, create_time) VALUES
('平台计价规则调整公告', '自2026年11月1日起，经济型车型起步价调整为8元（含3公里），超出部分按1.8元/公里计费，时长费0.35元/分钟，夜间（23:00-06:00）加价20%。', '运营部', 1, '2026-10-25 10:00:00'),
('关于规范司机服务行为的通知', '近期接到部分乘客反馈，请各位司机师傅在接单后5分钟内联系乘客，上车前核对手机号后四位，行程中不得接打与业务无关的电话。', '运营部', 1, '2026-10-20 15:30:00'),
('国庆假期服务保障安排', '国庆期间平台客服热线保持7×24小时在线，司机提现审核时间为每日9:00-18:00。', '客服中心', 1, '2026-09-30 09:00:00'),
('司机端接单规则说明', '司机出车后进入接单大厅，系统按距离优先派单，接单后请尽快前往乘客起点，超过15分钟未到达乘客可无责取消。', '运营部', 1, '2026-09-15 11:20:00');
