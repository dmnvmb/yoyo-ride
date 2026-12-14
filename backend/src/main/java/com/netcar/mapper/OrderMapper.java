package com.netcar.mapper;

import com.netcar.annotation.AutoFill;
import com.netcar.annotation.OperationType;
import com.netcar.entity.Order;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {

    @Insert("insert into t_order(order_no, passenger_id, driver_id, car_type_id, start_addr, start_lng, start_lat, " +
            "end_addr, end_lng, end_lat, distance, duration, estimated_price, status, pay_status, eval_status, create_time) " +
            "values(#{orderNo}, #{passengerId}, #{driverId}, #{carTypeId}, #{startAddr}, #{startLng}, #{startLat}, " +
            "#{endAddr}, #{endLng}, #{endLat}, #{distance}, #{duration}, #{estimatedPrice}, #{status}, #{payStatus}, " +
            "#{evalStatus}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @AutoFill(OperationType.INSERT)
    int insert(Order order);

    @Select("select * from t_order where id = #{id}")
    Order findById(@Param("id") Integer id);

    /** 订单详情：关联乘客、司机、车辆、车型 */
    @Select("select o.*, p.nickname as passenger_name, p.phone as passenger_phone, " +
            "d.real_name as driver_name, d.phone as driver_phone, d.rating as driver_rating, " +
            "c.name as car_type_name, v.plate_no, v.brand, v.color " +
            "from t_order o " +
            "left join t_passenger p on p.id = o.passenger_id " +
            "left join t_driver d on d.id = o.driver_id " +
            "left join t_vehicle v on v.driver_id = o.driver_id and v.status = 1 " +
            "left join t_car_type c on c.id = o.car_type_id " +
            "where o.id = #{id} limit 1")
    Order findDetail(@Param("id") Integer id);

    @Update("update t_order set driver_id = #{driverId}, status = 1, accept_time = now() " +
            "where id = #{id} and status = 0")
    int accept(@Param("id") Integer id, @Param("driverId") Integer driverId);

    @Update("update t_order set status = 2, start_time = now() where id = #{id} and status = 1 and driver_id = #{driverId}")
    int start(@Param("id") Integer id, @Param("driverId") Integer driverId);

    @Update("update t_order set status = 3, finish_time = now(), actual_price = #{price}, pay_status = #{payStatus} " +
            "where id = #{id} and status = 2 and driver_id = #{driverId}")
    int finish(@Param("id") Integer id, @Param("driverId") Integer driverId,
               @Param("price") BigDecimal price, @Param("payStatus") Integer payStatus);

    @Update("update t_order set status = 4, cancel_time = now(), cancel_reason = #{reason} " +
            "where id = #{id} and status in (0, 1)")
    int cancel(@Param("id") Integer id, @Param("reason") String reason);

    @Update("update t_order set pay_status = 1 where id = #{id}")
    int markPaid(@Param("id") Integer id);

    @Update("update t_order set eval_status = 1 where id = #{id}")
    int markEvaluated(@Param("id") Integer id);

    /** 乘客行程列表 */
    @Select("<script>select o.*, d.real_name as driver_name, d.phone as driver_phone, c.name as car_type_name, v.plate_no " +
            "from t_order o left join t_driver d on d.id = o.driver_id " +
            "left join t_car_type c on c.id = o.car_type_id " +
            "left join t_vehicle v on v.driver_id = o.driver_id and v.status = 1 " +
            "where o.passenger_id = #{passengerId} " +
            "<if test='status != null'> and o.status = #{status}</if> " +
            "order by o.create_time desc limit #{offset}, #{size}</script>")
    List<Order> pageByPassenger(@Param("passengerId") Integer passengerId, @Param("status") Integer status,
                                @Param("offset") int offset, @Param("size") int size);

    @Select("<script>select count(*) from t_order where passenger_id = #{passengerId} " +
            "<if test='status != null'> and status = #{status}</if></script>")
    long countByPassenger(@Param("passengerId") Integer passengerId, @Param("status") Integer status);

    /** 司机行程列表 */
    @Select("<script>select o.*, p.nickname as passenger_name, p.phone as passenger_phone, c.name as car_type_name, v.plate_no " +
            "from t_order o left join t_passenger p on p.id = o.passenger_id " +
            "left join t_car_type c on c.id = o.car_type_id " +
            "left join t_vehicle v on v.driver_id = o.driver_id and v.status = 1 " +
            "where o.driver_id = #{driverId} " +
            "<if test='status != null'> and o.status = #{status}</if> " +
            "order by o.create_time desc limit #{offset}, #{size}</script>")
    List<Order> pageByDriver(@Param("driverId") Integer driverId, @Param("status") Integer status,
                             @Param("offset") int offset, @Param("size") int size);

    @Select("<script>select count(*) from t_order where driver_id = #{driverId} " +
            "<if test='status != null'> and status = #{status}</if></script>")
    long countByDriver(@Param("driverId") Integer driverId, @Param("status") Integer status);

    /** 司机当前进行中的订单 */
    @Select("select o.*, p.nickname as passenger_name, p.phone as passenger_phone, c.name as car_type_name " +
            "from t_order o left join t_passenger p on p.id = o.passenger_id " +
            "left join t_car_type c on c.id = o.car_type_id " +
            "where o.driver_id = #{driverId} and o.status in (1, 2) order by o.accept_time desc limit 1")
    Order findCurrentByDriver(@Param("driverId") Integer driverId);

    /** 接单大厅：待接单列表 */
    @Select("select o.*, p.nickname as passenger_name, p.phone as passenger_phone, c.name as car_type_name " +
            "from t_order o left join t_passenger p on p.id = o.passenger_id " +
            "left join t_car_type c on c.id = o.car_type_id " +
            "where o.status = 0 order by o.create_time desc limit 20")
    List<Order> listPending();

    /** 后台订单分页 */
    @Select("<script>select o.*, p.nickname as passenger_name, p.phone as passenger_phone, " +
            "d.real_name as driver_name, d.phone as driver_phone, c.name as car_type_name " +
            "from t_order o left join t_passenger p on p.id = o.passenger_id " +
            "left join t_driver d on d.id = o.driver_id left join t_car_type c on c.id = o.car_type_id " +
            "<where>" +
            "<if test='status != null'> and o.status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> and (o.order_no like concat('%',#{keyword},'%') or o.start_addr like concat('%',#{keyword},'%') or o.end_addr like concat('%',#{keyword},'%'))</if>" +
            "</where> order by o.create_time desc limit #{offset}, #{size}</script>")
    List<Order> pageAll(@Param("status") Integer status, @Param("keyword") String keyword,
                        @Param("offset") int offset, @Param("size") int size);

    @Select("<script>select count(*) from t_order " +
            "<where>" +
            "<if test='status != null'> and status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> and (order_no like concat('%',#{keyword},'%') or start_addr like concat('%',#{keyword},'%') or end_addr like concat('%',#{keyword},'%'))</if>" +
            "</where></script>")
    long countAll(@Param("status") Integer status, @Param("keyword") String keyword);

    /** 后台订单分页（PageHelper 版本）：SQL 不写 limit，由分页插件自动改写 */
    @Select("<script>select o.*, p.nickname as passenger_name, p.phone as passenger_phone, " +
            "d.real_name as driver_name, d.phone as driver_phone, c.name as car_type_name " +
            "from t_order o left join t_passenger p on p.id = o.passenger_id " +
            "left join t_driver d on d.id = o.driver_id left join t_car_type c on c.id = o.car_type_id " +
            "<where>" +
            "<if test='status != null'> and o.status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> and (o.order_no like concat('%',#{keyword},'%') or o.start_addr like concat('%',#{keyword},'%') or o.end_addr like concat('%',#{keyword},'%'))</if>" +
            "</where> order by o.create_time desc</script>")
    List<Order> pageAllByHelper(@Param("status") Integer status, @Param("keyword") String keyword);

    /** 定时任务扫描：待接单且创建时间超过阈值分钟数的订单 */
    @Select("select * from t_order where status = 0 and create_time < date_sub(now(), interval #{minutes} minute) limit 100")
    List<Order> listTimeoutWaiting(@Param("minutes") int minutes);

    @Select("select count(*) from t_order")
    int countTotal();

    @Select("select count(*) from t_order where date(create_time) = curdate()")
    int countToday();

    @Select("select count(*) from t_order where status = #{status}")
    int countByStatus(@Param("status") Integer status);

    /** 营业额只统计已支付的订单，避免把待支付金额算成收入 */
    @Select("select ifnull(sum(actual_price),0) from t_order where status = 3 and pay_status = 1 and date(finish_time) = curdate()")
    BigDecimal sumTodayAmount();

    @Select("select ifnull(sum(actual_price),0) from t_order where status = 3 and pay_status = 1")
    BigDecimal sumTotalAmount();

    @Select("select ifnull(sum(actual_price),0) from t_order where status = 3 and pay_status = 1 and date_format(finish_time,'%Y-%m') = date_format(curdate(),'%Y-%m')")
    BigDecimal sumMonthAmount();

    /** 近 N 天订单量 / 成交额趋势（成交额只算已支付） */
    @Select("select date_format(create_time, '%m-%d') as day, count(*) as orders, " +
            "ifnull(sum(case when status = 3 and pay_status = 1 then actual_price else 0 end), 0) as amount " +
            "from t_order where create_time >= date_sub(curdate(), interval #{days} day) " +
            "group by date_format(create_time, '%m-%d') order by day")
    List<Map<String, Object>> trend(@Param("days") int days);

    /** 24 小时下单分布 */
    @Select("select hour(create_time) as h, count(*) as c from t_order group by hour(create_time) order by h")
    List<Map<String, Object>> hourDistribution();

    /** 司机流水排行 */
    @Select("select d.real_name as name, count(o.id) as orders, ifnull(sum(o.actual_price),0) as amount " +
            "from t_order o join t_driver d on d.id = o.driver_id where o.status = 3 " +
            "group by d.id order by amount desc limit 6")
    List<Map<String, Object>> topDrivers();

    /** 司机收入统计：直接汇总钱包入账流水，保证「收益页」与「钱包」两个页面的数字完全一致 */
    @Select("select ifnull(sum(amount),0) from t_wallet_record where user_type = 'D' and user_id = #{driverId} and type = 3 and date(create_time) = curdate()")
    BigDecimal driverIncomeToday(@Param("driverId") Integer driverId);

    @Select("select ifnull(sum(amount),0) from t_wallet_record where user_type = 'D' and user_id = #{driverId} and type = 3")
    BigDecimal driverIncomeTotal(@Param("driverId") Integer driverId);

    @Select("select count(*) from t_order where driver_id = #{driverId} and status = 3 and date(finish_time) = curdate()")
    int driverOrdersToday(@Param("driverId") Integer driverId);

    @Select("select date_format(create_time, '%m-%d') as day, ifnull(sum(amount),0) as amount, count(*) as orders " +
            "from t_wallet_record where user_type = 'D' and user_id = #{driverId} and type = 3 " +
            "and create_time >= date_sub(curdate(), interval #{days} day) " +
            "group by date_format(create_time, '%m-%d') order by day")
    List<Map<String, Object>> driverTrend(@Param("driverId") Integer driverId, @Param("days") int days);

    /** 热门起点 TOP5 */
    @Select("select start_addr as name, count(*) as c from t_order group by start_addr order by c desc limit 5")
    List<Map<String, Object>> hotStarts();
}
