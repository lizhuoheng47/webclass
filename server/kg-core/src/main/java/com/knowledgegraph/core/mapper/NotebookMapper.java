package com.knowledgegraph.core.mapper;

import com.knowledgegraph.core.entity.Notebook;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface NotebookMapper {
    int insert(Notebook notebook);

    int update(Notebook notebook);

    int deleteById(Long id);

    Notebook findById(Long id);

    List<Notebook> findByUserId(Long userId);

    List<Notebook> findAll();
}
