# -*- coding: utf-8 -*-
"""生成订单/评价/投诉/流水演示数据，输出 seed_data.sql"""
import random, datetime

random.seed(20251030)

PLACES = [
    ("广州白云学院正门", 113.2980, 23.3790),
    ("广州市天河区体育西路地铁站", 113.3220, 23.1350),
    ("广州南站西广场", 113.2640, 22.9910),
    ("珠江新城花城汇", 113.3310, 23.1190),
    ("广州塔售票处", 113.3240, 23.1060),
    ("中山大学南校区北门", 113.2960, 23.0960),
    ("琶洲会展中心3号门", 113.3700, 23.1020),
    ("白云机场T2航站楼", 113.3080, 23.3920),
    ("大学城贝岗商业街", 113.3850, 23.0510),
    ("北京路步行街南口", 113.2680, 23.1250),
    ("广州东站1号门", 113.3250, 23.1490),
    ("华南理工大学五山校区", 113.3470, 23.1520),
    ("越秀公园正门口", 113.2650, 23.1400),
    ("客村立交地铁站", 113.3180, 23.0930),
    ("广园客运站", 113.2930, 23.1680),
]

CANCEL_REASONS = ["司机预计到达时间过长", "临时改变行程", "等待时间过久", "选错上下车地点", "重复下单"]
TAGS = ["准时到达", "车内整洁", "驾驶平稳", "服务热情", "路线熟悉", "车况良好"]
CONTENTS = [
    "师傅很准时，车也很干净，一路很稳。",
    "接单速度快，态度好，下次还会叫。",
    "空调温度刚好，师傅主动帮忙搬行李。",
    "熟悉路线，避开拥堵路段，比预估早到十分钟。",
    "整体不错，就是车内有点异味。",
    "司机师傅很客气，五星好评。",
    "夜间行车很稳，安全感强。",
]

now = datetime.datetime(2026, 11, 2, 13, 30, 0)
lines = []
lines.append("-- 订单 / 评价 / 投诉 / 流水 演示数据（脚本生成）")
lines.append("USE netcar;")

orders = []   # (idx, passenger, driver, cartype, start, end, dist, dur, price, status, t, ...)
seq = 0
for day in range(14, -1, -1):
    d = now - datetime.timedelta(days=day)
    n = random.randint(9, 16) if day > 0 else 6
    for _ in range(n):
        seq += 1
        t = d.replace(hour=random.randint(7, 22), minute=random.randint(0, 59), second=random.randint(0, 59))
        if t > now:
            t = now - datetime.timedelta(minutes=random.randint(5, 90))
        p = random.choice([1, 1, 1, 2, 2, 3, 4])
        drv = random.choice([1, 1, 2, 2, 3])
        ct = random.choice([1, 1, 1, 2, 2, 3, 5])
        a, b = random.sample(PLACES, 2)
        dist = round(random.uniform(1.8, 26.0), 2)
        dur = int(dist * random.uniform(2.4, 3.6))
        base = {1: (8, 1.8, 0.35), 2: (12, 2.4, 0.45), 3: (20, 3.6, 0.6), 4: (35, 5.5, 0.9), 5: (6, 1.2, 0.2)}[ct]
        price = round(base[0] + max(0, dist - 3) * base[1] + dur * base[2], 2)
        if day == 0:
            status = random.choice([0, 1, 2, 3, 3])
        else:
            status = 3 if random.random() > 0.12 else 4
        orders.append(dict(seq=seq, p=p, drv=drv, ct=ct, a=a, b=b, dist=dist, dur=dur,
                           price=price, status=status, t=t, day=day))

lines.append("INSERT INTO t_order (id, order_no, passenger_id, driver_id, car_type_id, start_addr, start_lng, start_lat, end_addr, end_lng, end_lat, distance, duration, estimated_price, status, actual_price, pay_status, eval_status, cancel_reason, create_time, accept_time, start_time, finish_time, cancel_time) VALUES")

# 重新生成行（去掉多余占位列）
rows = []
for o in orders:
    no = "NC%s%04d" % (o["t"].strftime("%Y%m%d"), o["seq"])
    accept = start = finish = cancel = "NULL"
    actual = "NULL"
    pay = 0
    drv = o["drv"] if o["status"] != 0 else None
    if o["status"] in (1, 2, 3):
        accept = "'%s'" % (o["t"] + datetime.timedelta(minutes=2)).strftime("%Y-%m-%d %H:%M:%S")
    if o["status"] in (2, 3):
        start = "'%s'" % (o["t"] + datetime.timedelta(minutes=8)).strftime("%Y-%m-%d %H:%M:%S")
    if o["status"] == 3:
        finish = "'%s'" % (o["t"] + datetime.timedelta(minutes=8 + o["dur"])).strftime("%Y-%m-%d %H:%M:%S")
        actual = "%.2f" % o["price"]
        pay = 1
    if o["status"] == 4:
        cancel = "'%s'" % (o["t"] + datetime.timedelta(minutes=random.randint(1, 6))).strftime("%Y-%m-%d %H:%M:%S")
    rows.append("(%d,'%s',%d,%s,%d,'%s',%.4f,%.4f,'%s',%.4f,%.4f,%.2f,%d,%.2f,%d,%s,%d,0,%s,'%s',%s,%s,%s,%s)"
                % (o["seq"], no, o["p"], ("%d" % drv) if drv else "NULL", o["ct"],
                   o["a"][0], o["a"][1], o["a"][2], o["b"][0], o["b"][1], o["b"][2],
                   o["dist"], o["dur"], o["price"], o["status"], actual, pay,
                   ("NULL" if o["status"] != 4 else "'%s'" % random.choice(CANCEL_REASONS)),
                   o["t"].strftime("%Y-%m-%d %H:%M:%S"), accept, start, finish, cancel))
lines.append(",\n".join(rows) + ";")

# 评价：取最近的已完成订单
done = [o for o in orders if o["status"] == 3][-60:]
ev = []
for i, o in enumerate(done, 1):
    score = random.choices([5, 5, 5, 4, 4, 3], k=1)[0]
    ev.append("(%d,%d,%d,%d,%d,'%s','%s','%s')" % (
        i, o["seq"], o["p"], o["drv"], score,
        random.choice(TAGS), random.choice(CONTENTS),
        (o["t"] + datetime.timedelta(minutes=12 + o["dur"])).strftime("%Y-%m-%d %H:%M:%S")))
lines.append("INSERT INTO t_evaluation (id, order_id, passenger_id, driver_id, score, tag, content, create_time) VALUES\n" + ",\n".join(ev) + ";")
lines.append("UPDATE t_order o JOIN t_evaluation e ON e.order_id = o.id SET o.eval_status = 1;")

# 投诉
comp = [
    (1, 1, 1, "司机服务态度", "上车时司机一直在打电话，提醒后态度不太好。", 0, None, None, "2026-10-31 19:20:00"),
    (2, 2, 2, "绕路多收费", "从体育西路到客村正常不到10公里，实际走了15公里，费用明显偏高。", 1, "已核实行程轨迹，确认存在绕路行为，已向乘客退还差额并扣除司机服务分5分。", "2026-10-30 10:15:00", "2026-10-29 08:40:00"),
    (3, 3, 3, "车内卫生", "车内有明显烟味，座椅上还有杂物。", 2, "已通知司机整改并完成车辆清洁复检，感谢您的反馈。", "2026-10-26 16:30:00", "2026-10-25 21:05:00"),
    (4, None, None, "平台计费疑问", "夜间加价的比例是怎么算的？订单里没有说明。", 2, "夜间23:00-06:00按车型夜间系数加价，已在订单详情页增加计费明细展示。", "2026-10-22 11:00:00", "2026-10-21 23:40:00"),
]
lines.append("INSERT INTO t_complaint (id, order_id, passenger_id, driver_id, type, content, status, reply, reply_time, create_time) VALUES")
crow = []
for c in comp:
    crow.append("(%d,%s,%d,%s,'%s','%s',%d,%s,%s,'%s')" % (
        c[0], "NULL" if c[1] is None else c[1], 1 if c[2] is None else c[2],
        "NULL" if c[2] is None else c[2], c[3], c[4], c[5],
        "NULL" if c[6] is None else "'%s'" % c[6],
        "NULL" if c[7] is None else "'%s'" % c[7], c[8]))
lines.append(",\n".join(crow) + ";")

# 钱包流水
w = []
wid = 0
for o in [x for x in orders if x["status"] == 3][-40:]:
    wid += 1
    w.append("(%d,'P',%d,2,%.2f,0.00,'NC%s%04d','行程支付','%s')" % (
        wid, o["p"], -o["price"], o["t"].strftime("%Y%m%d"), o["seq"],
        (o["t"] + datetime.timedelta(minutes=10 + o["dur"])).strftime("%Y-%m-%d %H:%M:%S")))
for o in [x for x in orders if x["status"] == 3][-40:]:
    wid += 1
    w.append("(%d,'D',%d,3,%.2f,0.00,'NC%s%04d','订单收入','%s')" % (
        wid, o["drv"], round(o["price"] * 0.8, 2), o["t"].strftime("%Y%m%d"), o["seq"],
        (o["t"] + datetime.timedelta(minutes=12 + o["dur"])).strftime("%Y-%m-%d %H:%M:%S")))
w.append("(%d,'P',1,1,200.00,268.50,NULL,'余额充值','2026-10-28 20:11:00')" % (wid + 1))
w.append("(%d,'P',2,1,100.00,196.00,NULL,'余额充值','2026-10-27 09:32:00')" % (wid + 2))
w.append("(%d,'D',1,5,-500.00,1860.40,NULL,'司机提现','2026-10-27 18:00:00')" % (wid + 3))
lines.append("INSERT INTO t_wallet_record (id, user_type, user_id, type, amount, balance_after, order_no, remark, create_time) VALUES")
lines.append(",\n".join(w) + ";")

lines.append("-- 同步司机累计订单数与评分")
lines.append("UPDATE t_driver d SET d.total_orders = (SELECT COUNT(*) FROM t_order o WHERE o.driver_id = d.id AND o.status = 3) + d.total_orders;")
lines.append("UPDATE t_driver d SET d.rating = ROUND((SELECT AVG(e.score) FROM t_evaluation e WHERE e.driver_id = d.id), 1) WHERE EXISTS (SELECT 1 FROM t_evaluation e WHERE e.driver_id = d.id);")

with open("seed_data.sql", "w", encoding="utf-8") as f:
    f.write("\n\n".join(lines) + "\n")
print("orders:", len(orders), "eval:", len(ev), "wallet:", len(w))
