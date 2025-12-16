package com.knowledgegraph.server.mapper;

import com.knowledgegraph.server.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    User findByUsername(String username);

    User findById(Long id);

    void insert(User user);

    void update(User user);

    int countUsers();
}
