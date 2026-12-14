package com.netcar.mapper;

import com.netcar.entity.Driver;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface DriverMapper {

    @Select("select * from t_driver where phone = #{phone}")
    Driver findByPhone(@Param("phone") String phone);

    @Select("select * from t_driver where id = #{id}")
    Driver findById(@Param("id") Integer id);

    /** 司机详情（含车辆信息） */
    @Select("select d.*, v.plate_no, v.car_type_id, c.name as car_type_name from t_driver d " +
            "left join t_vehicle v on v.driver_id = d.id and v.status = 1 " +
            "left join t_car_type c on c.id = v.car_type_id where d.id = #{id} limit 1")
    Driver findDetail(@Param("id") Integer id);

    @Insert("insert into t_driver(phone, password, real_name, gender, id_card, license_no, balance, rating, " +
            "total_orders, online, status, create_time) values(#{phone}, #{password}, #{realName}, #{gender}, " +
            "#{idCard}, #{licenseNo}, 0, 5.0, 0, 0, 0, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Driver driver);

    @Update("update t_driver set online = #{online} where id = #{id}")
    int updateOnline(@Param("id") Integer id, @Param("online") Integer online);

    @Update("update t_driver set status = #{status}, audit_remark = #{remark} where id = #{id}")
    int audit(@Param("id") Integer id, @Param("status") Integer status, @Param("remark") String remark);

    @Update("update t_driver set balance = balance + #{amount} where id = #{id}")
    int addBalance(@Param("id") Integer id, @Param("amount") BigDecimal amount);

    @Update("update t_driver set total_orders = total_orders + 1 where id = #{id}")
    int increaseOrders(@Param("id") Integer id);

    @Update("update t_driver set rating = #{rating} where id = #{id}")
    int updateRating(@Param("id") Integer id, @Param("rating") BigDecimal rating);

    @Select("select avg(score) from t_evaluation where driver_id = #{id}")
    BigDecimal avgScore(@Param("id") Integer id);

    @Select("<script>select d.*, v.plate_no, c.name as car_type_name from t_driver d " +
            "left join t_vehicle v on v.id = (select min(v2.id) from t_vehicle v2 where v2.driver_id = d.id and v2.status = 1) " +
            "left join t_car_type c on c.id = v.car_type_id " +
            "<where>" +
            "<if test='status != null'> and d.status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> and (d.phone like concat('%',#{keyword},'%') or d.real_name like concat('%',#{keyword},'%') or v.plate_no like concat('%',#{keyword},'%'))</if>" +
            "</where> order by d.id desc limit #{offset}, #{size}</script>")
    List<Driver> page(@Param("status") Integer status, @Param("keyword") String keyword,
                      @Param("offset") int offset, @Param("size") int size);

    @Select("<script>select count(distinct d.id) from t_driver d left join t_vehicle v on v.driver_id = d.id " +
            "<where>" +
            "<if test='status != null'> and d.status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> and (d.phone like concat('%',#{keyword},'%') or d.real_name like concat('%',#{keyword},'%') or v.plate_no like concat('%',#{keyword},'%'))</if>" +
            "</where></script>")
    long count(@Param("status") Integer status, @Param("keyword") String keyword);

    @Select("select count(*) from t_driver")
    int countAll();

    @Select("select count(*) from t_driver where status = 1")
    int countApproved();

    @Select("select count(*) from t_driver where status = 0")
    int countPending();
}
