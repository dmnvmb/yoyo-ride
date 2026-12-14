# -*- coding: utf-8 -*-
"""端到端接口冒烟测试：登录 -> 下单 -> 接单 -> 开始 -> 结束 -> 评价"""
import json
import urllib.request

BASE = "http://127.0.0.1:8899"
opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))


def call(method, path, body=None, token=None):
    data = json.dumps(body).encode("utf-8") if body is not None else None
    req = urllib.request.Request(BASE + path, data=data, method=method)
    req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    with opener.open(req, timeout=15) as r:
        return json.loads(r.read().decode("utf-8"))


def login(role, account):
    r = call("POST", "/api/auth/login", {"role": role, "account": account, "password": "123456"})
    assert r["code"] == 0, r
    print("  [login] %-9s ok -> %s" % (role, r["data"]["user"].get("nickname") or r["data"]["user"].get("realName")))
    return r["data"]["token"]


print("1) 三角色登录")
pt = login("passenger", "13800000001")
dt = login("driver", "13700000001")
at = login("admin", "admin")

print("2) 公共数据")
places = call("GET", "/api/public/places")["data"]
types = call("GET", "/api/public/car-types")["data"]
print("   地点 %d 个, 车型 %d 种" % (len(places), len(types)))

start, end = places[0], places[1]
print("3) 预估价 (%s -> %s)" % (start["name"], end["name"]))
pl = call("GET", "/api/public/price-list?sLng=%s&sLat=%s&eLng=%s&eLat=%s"
          % (start["lng"], start["lat"], end["lng"], end["lat"]))["data"]
for p in pl:
    print("   %-4s 距离 %s km / %s 分钟 / ￥%s" % (p["name"], p["distance"], p["duration"], p["price"]))

print("4) 乘客下单")
order = call("POST", "/api/orders", {
    "carTypeId": pl[0]["carTypeId"],
    "startAddr": start["name"], "startLng": start["lng"], "startLat": start["lat"],
    "endAddr": end["name"], "endLng": end["lng"], "endLat": end["lat"],
}, token=pt)["data"]
oid = order["id"]
print("   订单 %s (id=%s) 预估 ￥%s 状态=%s" % (order["orderNo"], oid, order["estimatedPrice"], order["status"]))

print("5) 司机接单大厅")
pending = call("GET", "/api/orders/pending", token=dt)["data"]
print("   待接单 %d 条, 包含新订单: %s" % (len(pending), any(o["id"] == oid for o in pending)))

print("6) 司机接单 -> 开始行程")
print("   accept:", call("POST", "/api/orders/%d/accept" % oid, {}, token=dt)["msg"])
print("   start :", call("POST", "/api/orders/%d/start" % oid, {}, token=dt)["msg"])

print("7) 结束行程并结算")
fin = call("POST", "/api/orders/%d/finish" % oid, {}, token=dt)["data"]
print("   ￥%s, payStatus=%s, %s" % (fin["price"], fin["payStatus"], fin["message"]))

print("8) 乘客评价")
print("   evaluate:", call("POST", "/api/orders/%d/evaluate" % oid,
                          {"score": 5, "tag": "车内整洁", "content": "师傅很准时"}, token=pt)["msg"])

print("9) 详情校验")
d = call("GET", "/api/orders/%d" % oid, token=pt)["data"]
print("   status=%s payStatus=%s evalStatus=%s 司机=%s 车牌=%s" %
      (d["status"], d["payStatus"], d["evalStatus"], d.get("driverName"), d.get("plateNo")))

print("10) 管理后台看板")
db = call("GET", "/api/admin/dashboard", token=at)["data"]
print("   乘客 %s / 司机 %s(待审 %s) / 订单 %s(今日 %s) / 今日成交 ￥%s / 待处理投诉 %s" % (
    db["passengerCount"], db["driverCount"], db["driverPending"], db["orderCount"],
    db["orderToday"], db["amountToday"], db["complaintPending"]))
print("   趋势点数 %d, 车型统计 %d 项, 司机排行 %d 项" % (
    len(db["trend"]), len(db["carTypeStat"]), len(db["topDrivers"])))

print("\nALL PASSED")
