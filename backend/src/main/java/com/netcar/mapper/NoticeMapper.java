package com.netcar.mapper;

import com.netcar.entity.Notice;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface NoticeMapper {

    @Select("select * from t_notice where status = 1 order by create_time desc")
    List<Notice> listPublished();

    @Select("select * from t_notice order by create_time desc")
    List<Notice> listAll();

    @Select("select * from t_notice where id = #{id}")
    Notice findById(@Param("id") Integer id);

    @Insert("insert into t_notice(title, content, publisher, status, create_time) " +
            "values(#{title}, #{content}, #{publisher}, 1, now())")
    int insert(Notice notice);

    @Update("update t_notice set title = #{title}, content = #{content}, status = #{status} where id = #{id}")
    int update(Notice notice);

    @Delete("delete from t_notice where id = #{id}")
    int delete(@Param("id") Integer id);
}
