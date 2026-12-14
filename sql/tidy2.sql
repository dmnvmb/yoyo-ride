USE netcar;
-- 185 保持为司机 1 的唯一进行中订单，乘客改为 2 号，保证演示乘客空闲
UPDATE t_order SET passenger_id = 2, driver_id = 1, status = 1,
  create_time = '2026-11-02 13:26:35', accept_time = '2026-11-02 13:28:10' WHERE id = 185;
-- 184 结束为已完成订单，避免同一司机存在两笔进行中订单
UPDATE t_order SET status = 3, pay_status = 1, eval_status = 1, actual_price = 26.40,
  create_time = '2026-11-02 12:52:00', accept_time = '2026-11-02 12:53:41',
  start_time = '2026-11-02 12:59:10', finish_time = '2026-11-02 13:21:44' WHERE id = 184;
-- 189 号订单编号规范化
UPDATE t_order SET order_no = 'NC202611020189', create_time = '2026-11-02 13:12:00' WHERE id = 189;
SELECT id, order_no, passenger_id, driver_id, status FROM t_order WHERE status IN (0,1,2) ORDER BY id;
SELECT count(*) AS p1_active FROM t_order WHERE passenger_id = 1 AND status IN (0,1,2);
