package com.knowledgegraph.core.mapper;

import com.knowledgegraph.core.entity.Node;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface NodeMapper {
    List<Node> findAll();

    Node findById(Long id);

    void insert(Node node);

    int update(Node node);

    void deleteById(Long id);

    List<Node> findByNotebookId(Long notebookId);

    List<Node> findByParentId(Long parentId);
    
    List<Node> findByUserId(Long userId);
}
