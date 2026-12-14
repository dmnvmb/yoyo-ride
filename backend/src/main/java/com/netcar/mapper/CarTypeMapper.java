package com.netcar.mapper;

import com.netcar.entity.CarType;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CarTypeMapper {

    @Select("select * from t_car_type order by sort asc")
    List<CarType> listAll();

    @Select("select * from t_car_type where status = 1 order by sort asc")
    List<CarType> listEnabled();

    @Select("select * from t_car_type where id = #{id}")
    CarType findById(@Param("id") Integer id);

    @Insert("insert into t_car_type(name, icon, base_price, base_km, price_per_km, price_per_min, night_rate, " +
            "description, sort, status) values(#{name}, #{icon}, #{basePrice}, #{baseKm}, #{pricePerKm}, " +
            "#{pricePerMin}, #{nightRate}, #{description}, #{sort}, #{status})")
    int insert(CarType carType);

    @Update("update t_car_type set name = #{name}, base_price = #{basePrice}, base_km = #{baseKm}, " +
            "price_per_km = #{pricePerKm}, price_per_min = #{pricePerMin}, night_rate = #{nightRate}, " +
            "description = #{description}, sort = #{sort}, status = #{status} where id = #{id}")
    int update(CarType carType);

    @Update("update t_car_type set status = #{status} where id = #{id}")
    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    @Select("select c.name, count(o.id) as total from t_car_type c left join t_order o on o.car_type_id = c.id " +
            "group by c.id order by c.sort")
    List<java.util.Map<String, Object>> countByType();
}
