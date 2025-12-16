package com.knowledgegraph.server.mapper;

import com.knowledgegraph.server.entity.Link;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface LinkMapper {
    List<Link> findAll();

    void insert(Link link);

    void deleteById(Long id);

    void deleteByNodeId(Long nodeId);
}
