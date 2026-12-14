package com.netcar.mapper;

import com.netcar.entity.Vehicle;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface VehicleMapper {

    @Select("select * from t_vehicle where driver_id = #{driverId} and status = 1 limit 1")
    Vehicle findByDriverId(@Param("driverId") Integer driverId);

    @Insert("insert into t_vehicle(driver_id, plate_no, brand, model, color, car_type_id, seat_num, status, create_time) " +
            "values(#{driverId}, #{plateNo}, #{brand}, #{model}, #{color}, #{carTypeId}, #{seatNum}, 1, now())")
    int insert(Vehicle vehicle);

    @Update("update t_vehicle set plate_no = #{plateNo}, brand = #{brand}, model = #{model}, color = #{color}, " +
            "car_type_id = #{carTypeId}, seat_num = #{seatNum} where driver_id = #{driverId}")
    int updateByDriver(Vehicle vehicle);

    @Select("select v.*, c.name as car_type_name, d.real_name as driver_name from t_vehicle v " +
            "left join t_car_type c on c.id = v.car_type_id left join t_driver d on d.id = v.driver_id " +
            "order by v.id desc")
    List<Vehicle> listAll();
}
