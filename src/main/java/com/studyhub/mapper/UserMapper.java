package com.studyhub.mapper;

import com.studyhub.entity.User;

import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {
    @Select("SELECT * FROM studyhub.users WHERE username = #{username}")
    User findByUsername(String username);
    @Insert("INSERT INTO studyhub.users (username, password_hash, age) VALUES (#{username}, #{passwordHash}, #{age})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int register(User user);

    @Update("UPDATE studyhub.users SET avatar_key = #{avatarKey} WHERE id = #{userId}")
    int updateAvatarKey(
            @Param("userId") Integer userId,
            @Param("avatarKey") String avatarKey
    );
    @Select("SELECT * FROM studyhub.users WHERE id = #{userId}")
    User getUserInfo(Integer userId);
}
