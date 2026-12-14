package com.netcar.mapper;

import com.netcar.entity.Evaluation;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface EvaluationMapper {

    @Insert("insert into t_evaluation(order_id, passenger_id, driver_id, score, tag, content, create_time) " +
            "values(#{orderId}, #{passengerId}, #{driverId}, #{score}, #{tag}, #{content}, now())")
    int insert(Evaluation evaluation);

    @Select("select * from t_evaluation where order_id = #{orderId}")
    Evaluation findByOrderId(@Param("orderId") Integer orderId);

    @Select("select e.*, p.nickname as passenger_name, o.order_no from t_evaluation e " +
            "left join t_passenger p on p.id = e.passenger_id left join t_order o on o.id = e.order_id " +
            "where e.driver_id = #{driverId} order by e.create_time desc limit #{limit}")
    List<Evaluation> listByDriver(@Param("driverId") Integer driverId, @Param("limit") int limit);

    @Select("select e.*, d.real_name as driver_name, o.order_no from t_evaluation e " +
            "left join t_driver d on d.id = e.driver_id left join t_order o on o.id = e.order_id " +
            "order by e.create_time desc limit #{offset}, #{size}")
    List<Evaluation> pageAll(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(*) from t_evaluation")
    long countAll();

    @Select("select round(avg(score),1) from t_evaluation")
    Double avgScore();

    @Select("select score as name, count(*) as value from t_evaluation group by score order by score")
    List<Map<String, Object>> scoreDistribution();
}
