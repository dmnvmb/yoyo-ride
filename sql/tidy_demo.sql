USE netcar;

-- 让演示乘客（13800000001）保持空闲，便于展示叫车表单
UPDATE t_order SET passenger_id = 2 WHERE id = 189;
UPDATE t_order SET passenger_id = 2 WHERE id = 184;

-- 182 号订单按真实节奏补全时间线（已完成、待评价）
UPDATE t_order
SET status = 3,
    pay_status = 1,
    eval_status = 0,
    actual_price = 38.60,
    distance = 9.60,
    duration = 27,
    estimated_price = 38.60,
    order_no = 'NC202611020182',
    create_time = '2026-11-02 09:12:06',
    accept_time = '2026-11-02 09:14:22',
    start_time = '2026-11-02 09:20:41',
    finish_time = '2026-11-02 09:52:18'
WHERE id = 182;

-- 185 号订单：司机接驾中，作为司机端"进行中订单"演示
UPDATE t_order
SET passenger_id = 1,
    driver_id = 1,
    order_no = 'NC202611020185',
    create_time = '2026-11-02 13:26:35',
    accept_time = '2026-11-02 13:28:10'
WHERE id = 185;

-- 188 号：待接单，进入接单大厅
UPDATE t_order SET order_no = 'NC202611020188', create_time = '2026-11-02 13:41:52' WHERE id = 188;

-- 司机 1 的余额与评分保持合理
UPDATE t_driver SET rating = 4.9, total_orders = 1287 WHERE id = 1;

SELECT id, order_no, passenger_id, driver_id, status, create_time FROM t_order WHERE status IN (0, 1, 2) ORDER BY id;
