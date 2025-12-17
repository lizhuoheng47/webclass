package com.knowledgegraph.system.mapper;

import com.knowledgegraph.system.entity.User;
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
