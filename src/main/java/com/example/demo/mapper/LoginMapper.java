package com.example.demo.mapper;

import com.example.demo.entity.Login;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface LoginMapper {


    @Select("SELECT `user`, `pwd` FROM `login`")
    List<Login> findAll();
    @Select("SELECT user, pwd FROM login WHERE user = #{user}")
    Login findByUser(String user);

    @Insert("INSERT INTO login (user, pwd) VALUES (#{user}, #{pwd})")
    void insert(Login login);
}