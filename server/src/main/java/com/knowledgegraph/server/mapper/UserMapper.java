package com.knowledgegraph.server.mapper;

import com.knowledgegraph.server.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    User findByUsername(String username);

    void insert(User user);
}
