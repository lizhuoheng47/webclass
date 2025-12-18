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
    public List<Notebook> getUserNotebooks(@RequestParam(required = false, defaultValue = "1") Long userId) {
        // TODO: Get actual userId from context/session
        return notebookService.getUserNotebooks(userId);
    }

    @PostMapping
    public Notebook createNotebook(@RequestBody Notebook notebook) {
        // TODO: Get actual userId
        if (notebook.getUserId() == null) {
            notebook.setUserId(1L);
        }
        return notebookService.createNotebook(notebook.getName(), notebook.getDescription(), notebook.getUserId());
    }

    @DeleteMapping("/{id}")
    public void deleteNotebook(@PathVariable Long id) {
        notebookService.deleteNotebook(id);
    }

    @PutMapping("/{id}")
    public Notebook updateNotebook(@PathVariable Long id, @RequestBody Notebook notebook) {
        notebook.setId(id);
        return notebookService.updateNotebook(notebook);
    }

    @GetMapping("/{id}")
    public Notebook getNotebookById(@PathVariable Long id) {
        return notebookService.getNotebookById(id);
    }

    @PostMapping("/import")
    public Notebook importMarkdown(@RequestParam("file") MultipartFile file,
            @RequestParam(required = false, defaultValue = "1") Long userId) {
        return notebookService.importMarkdown(file, userId);
    }
}
