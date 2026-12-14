package com.netcar.mapper;

import com.netcar.entity.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Date;

@Mapper
public interface AdminMapper {

    @Select("select * from t_admin where username = #{username}")
    Admin findByUsername(@Param("username") String username);

    @Select("select * from t_admin where id = #{id}")
    Admin findById(@Param("id") Integer id);

    @Update("update t_admin set password = #{password} where id = #{id}")
    int updatePassword(@Param("id") Integer id, @Param("password") String password);

    @Select("select count(*) from t_admin")
    int count();

    @Select("select now()")
    Date now();
}
