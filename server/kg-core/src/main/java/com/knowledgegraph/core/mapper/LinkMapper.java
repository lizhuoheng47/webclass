package com.knowledgegraph.core.mapper;

import com.knowledgegraph.core.entity.Link;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface LinkMapper {
    Link findBySourceAndTarget(@Param("sourceId") Long sourceId, @Param("targetId") Long targetId);

    List<Link> findByNotebookId(Long notebookId);

    List<Link> findAll();

    void insert(Link link);

    void deleteById(Long id);

    void deleteByNodeId(Long nodeId);
}
