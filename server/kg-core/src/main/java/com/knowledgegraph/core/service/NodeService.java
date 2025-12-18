package com.knowledgegraph.core.service;

import com.knowledgegraph.core.entity.Node;
import java.util.List;

public interface NodeService {
    Node createNode(Node node);

    Node updateNode(Node node);

    Node getNodeById(Long id);

    List<Node> getNodesByNotebookId(Long notebookId);

    /**
     * Delete a node with specific strategy for children
     * 
     * @param nodeId         The node ID
     * @param deleteChildren true to cascade delete, false to re-parent children to
     *                       grandparent
     */
    void deleteNode(Long nodeId, boolean deleteChildren);

    String getRecursiveContent(Long nodeId);
}
