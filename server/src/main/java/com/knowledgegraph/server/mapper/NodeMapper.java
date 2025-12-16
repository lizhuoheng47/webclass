package com.knowledgegraph.server.mapper;

import com.knowledgegraph.server.entity.Node;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface NodeMapper {
    List<Node> findAll();

    Node findById(Long id);

    void insert(Node node);

    void update(Node node);

    void deleteById(Long id);
}
