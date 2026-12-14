USE netcar;
INSERT INTO t_order (order_no, passenger_id, driver_id, car_type_id, start_addr, start_lng, start_lat, end_addr, end_lng, end_lat, distance, duration, estimated_price, status, pay_status, eval_status, create_time) VALUES
('NC202611020901', 2, NULL, 1, '广州白云学院正门', 113.298000, 23.379000, '广州市天河区体育西路地铁站', 113.322000, 23.135000, 18.60, 42, 42.15, 0, 0, 0, '2026-11-02 13:05:00'),
('NC202611020902', 1, NULL, 2, '珠江新城花城汇', 113.331000, 23.119000, '广州东站1号门', 113.325000, 23.149000, 4.20, 15, 22.35, 0, 0, 0, '2026-11-02 13:12:00');
