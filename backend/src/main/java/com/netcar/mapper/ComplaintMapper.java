package com.netcar.mapper;

import com.netcar.entity.Complaint;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ComplaintMapper {

    @Insert("insert into t_complaint(order_id, passenger_id, driver_id, type, content, status, create_time) " +
            "values(#{orderId}, #{passengerId}, #{driverId}, #{type}, #{content}, 0, now())")
    int insert(Complaint complaint);

    @Update("update t_complaint set status = 2, reply = #{reply}, reply_time = now() where id = #{id}")
    int reply(@Param("id") Integer id, @Param("reply") String reply);

    @Select("select c.*, p.nickname as passenger_name, d.real_name as driver_name, o.order_no from t_complaint c " +
            "left join t_passenger p on p.id = c.passenger_id left join t_driver d on d.id = c.driver_id " +
            "left join t_order o on o.id = c.order_id where c.passenger_id = #{passengerId} " +
            "order by c.create_time desc")
    List<Complaint> listByPassenger(@Param("passengerId") Integer passengerId);

    @Select("<script>select c.*, p.nickname as passenger_name, d.real_name as driver_name, o.order_no " +
            "from t_complaint c left join t_passenger p on p.id = c.passenger_id " +
            "left join t_driver d on d.id = c.driver_id left join t_order o on o.id = c.order_id " +
            "<where><if test='status != null'> and c.status = #{status}</if></where> " +
            "order by c.create_time desc limit #{offset}, #{size}</script>")
    List<Complaint> pageAll(@Param("status") Integer status, @Param("offset") int offset, @Param("size") int size);

    @Select("<script>select count(*) from t_complaint <where><if test='status != null'> and status = #{status}</if></where></script>")
    long count(@Param("status") Integer status);

    @Select("select count(*) from t_complaint where status = 0")
    int countPending();
}
