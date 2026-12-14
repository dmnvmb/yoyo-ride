package com.netcar.mapper;

import com.netcar.entity.WalletRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WalletMapper {

    @Insert("insert into t_wallet_record(user_type, user_id, type, amount, balance_after, order_no, remark, create_time) " +
            "values(#{userType}, #{userId}, #{type}, #{amount}, #{balanceAfter}, #{orderNo}, #{remark}, now())")
    int insert(WalletRecord record);

    @Select("select * from t_wallet_record where user_type = #{userType} and user_id = #{userId} " +
            "order by create_time desc limit #{limit}")
    List<WalletRecord> listByUser(@Param("userType") String userType, @Param("userId") Integer userId,
                                  @Param("limit") int limit);

    @Select("select ifnull(sum(case when type = 2 then 0 - amount else 0 end), 0) from t_wallet_record " +
            "where user_type = 'P' and user_id = #{userId}")
    java.math.BigDecimal totalConsume(@Param("userId") Integer userId);
}
