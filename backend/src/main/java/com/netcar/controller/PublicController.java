package com.netcar.controller;

import com.netcar.common.Result;
import com.netcar.entity.CarType;
import com.netcar.entity.Notice;
import com.netcar.mapper.CarTypeMapper;
import com.netcar.mapper.NoticeMapper;
import com.netcar.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 公共接口：地点、车型、公告、预估价（无需登录）
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    @Autowired
    private CarTypeMapper carTypeMapper;
    @Autowired
    private NoticeMapper noticeMapper;
    @Autowired
    private OrderService orderService;

    /** 演示用常用地点（真实项目应由地图服务提供） */
    @GetMapping("/places")
    public Result<List<Map<String, Object>>> places() {
        String[][] data = {
                {"广州白云学院正门", "113.2980", "23.3790"},
                {"广州市天河区体育西路地铁站", "113.3220", "23.1350"},
                {"广州南站西广场", "113.2640", "22.9910"},
                {"珠江新城花城汇", "113.3310", "23.1190"},
                {"广州塔售票处", "113.3240", "23.1060"},
                {"中山大学南校区北门", "113.2960", "23.0960"},
                {"琶洲会展中心3号门", "113.3700", "23.1020"},
                {"白云机场T2航站楼", "113.3080", "23.3920"},
                {"大学城贝岗商业街", "113.3850", "23.0510"},
                {"北京路步行街南口", "113.2680", "23.1250"},
                {"广州东站1号门", "113.3250", "23.1490"},
                {"华南理工大学五山校区", "113.3470", "23.1520"},
                {"越秀公园正门口", "113.2650", "23.1400"},
                {"客村立交地铁站", "113.3180", "23.0930"},
                {"广园客运站", "113.2930", "23.1680"}
        };
        List<Map<String, Object>> list = new ArrayList<>();
        for (String[] d : data) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", d[0]);
            m.put("lng", Double.valueOf(d[1]));
            m.put("lat", Double.valueOf(d[2]));
            list.add(m);
        }
        return Result.ok(list);
    }

    @GetMapping("/car-types")
    @Cacheable(cacheNames = "carTypes", key = "'enabled'")
    public Result<List<CarType>> carTypes() {
        return Result.ok(carTypeMapper.listEnabled());
    }

    @GetMapping("/notices")
    @Cacheable(cacheNames = "publishedNotices", key = "'list'")
    public Result<List<Notice>> notices() {
        return Result.ok(noticeMapper.listPublished());
    }

    @GetMapping("/notices/{id}")
    public Result<Notice> notice(@PathVariable Integer id) {
        return Result.ok(noticeMapper.findById(id));
    }

    /** 预估价列表：返回各车型的距离、时长与价格 */
    @GetMapping("/price-list")
    public Result<List<Map<String, Object>>> priceList(@RequestParam Double sLng, @RequestParam Double sLat,
                                                       @RequestParam Double eLng, @RequestParam Double eLat) {
        return Result.ok(orderService.priceList(sLng, sLat, eLng, eLat));
    }
}
