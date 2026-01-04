package com.knowledgegraph.core.controller;

import com.knowledgegraph.core.entity.Notebook;
import com.knowledgegraph.core.service.NotebookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/notebooks")
@CrossOrigin(origins = "http://localhost:5173")
public class NotebookController {

    @Autowired
    private NotebookService notebookService;

    @GetMapping
    public List<Notebook> getUserNotebooks() {
        Long userId = com.knowledgegraph.common.context.UserContext.getUserId();
        return notebookService.getUserNotebooks(userId);
    }

    @PostMapping
    public Notebook createNotebook(@RequestBody Notebook notebook) {
        Long userId = com.knowledgegraph.common.context.UserContext.getUserId();
        if (notebook.getUserId() == null) {
            notebook.setUserId(userId);
        }
        // Force the current user ID to prevent spoofing
        return notebookService.createNotebook(notebook.getName(), notebook.getDescription(), userId);
    }

    @DeleteMapping("/{id}")
    public void deleteNotebook(@PathVariable Long id) {
        // TODO: Validate that the notebook belongs to the current user
        notebookService.deleteNotebook(id);
    }

    @PutMapping("/{id}")
    public Notebook updateNotebook(@PathVariable Long id, @RequestBody Notebook notebook) {
        // TODO: Validate that the notebook belongs to the current user
        notebook.setId(id);
        return notebookService.updateNotebook(notebook);
    }

    @GetMapping("/{id}")
    public Notebook getNotebookById(@PathVariable Long id) {
        // TODO: Validate that the notebook belongs to the current user
        return notebookService.getNotebookById(id);
    }

    @PostMapping("/import")
    public Notebook importMarkdown(@RequestParam("file") MultipartFile file) {
        Long userId = com.knowledgegraph.common.context.UserContext.getUserId();
        return notebookService.importMarkdown(file, userId);
    }
}
