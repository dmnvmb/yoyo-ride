package com.netcar.mapper;

import com.netcar.entity.Passenger;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface PassengerMapper {

    @Select("select * from t_passenger where phone = #{phone}")
    Passenger findByPhone(@Param("phone") String phone);

    @Select("select * from t_passenger where id = #{id}")
    Passenger findById(@Param("id") Integer id);

    @Insert("insert into t_passenger(phone, password, nickname, real_name, gender, balance, status, create_time) " +
            "values(#{phone}, #{password}, #{nickname}, #{realName}, #{gender}, 0, 1, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Passenger passenger);

    @Update("update t_passenger set nickname = #{nickname}, real_name = #{realName}, gender = #{gender} where id = #{id}")
    int updateProfile(Passenger passenger);

    @Update("update t_passenger set balance = balance + #{amount} where id = #{id}")
    int addBalance(@Param("id") Integer id, @Param("amount") BigDecimal amount);

    @Update("update t_passenger set balance = balance - #{amount} where id = #{id} and balance >= #{amount}")
    int deductBalance(@Param("id") Integer id, @Param("amount") BigDecimal amount);

    @Update("update t_passenger set status = #{status} where id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Select("<script>select * from t_passenger " +
            "<where>" +
            "<if test='keyword != null and keyword != \"\"'> and (phone like concat('%',#{keyword},'%') or nickname like concat('%',#{keyword},'%') or real_name like concat('%',#{keyword},'%'))</if>" +
            "</where> order by id desc limit #{offset}, #{size}</script>")
    List<Passenger> page(@Param("keyword") String keyword, @Param("offset") int offset, @Param("size") int size);

    @Select("<script>select count(*) from t_passenger " +
            "<where>" +
            "<if test='keyword != null and keyword != \"\"'> and (phone like concat('%',#{keyword},'%') or nickname like concat('%',#{keyword},'%') or real_name like concat('%',#{keyword},'%'))</if>" +
            "</where></script>")
    long count(@Param("keyword") String keyword);

    @Select("select count(*) from t_passenger")
    int countAll();
}
