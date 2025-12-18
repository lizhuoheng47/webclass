package com.knowledgegraph.core.service;

import com.knowledgegraph.core.entity.Notebook;
import com.knowledgegraph.core.entity.Node;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface NotebookService {
    Notebook createNotebook(String name, String description, Long userId);

    void deleteNotebook(Long id);

    Notebook updateNotebook(Notebook notebook);

    Notebook getNotebookById(Long id);

    List<Notebook> getUserNotebooks(Long userId);

    /**
     * Import a markdown file as a new notebook
     */
    Notebook importMarkdown(MultipartFile file, Long userId);
}
