package com.exam.seating.dto;

import java.util.*;

/**
 * Response DTO sent after CSV upload or synthetic data generation.
 * Mirrors the JSON shape the React frontend expects.
 */
public class UploadResponse {
    private String message;
    private int studentCount;
    private GraphPayload graph;

    public UploadResponse() {}

    public UploadResponse(String message, int studentCount, GraphPayload graph) {
        this.message = message;
        this.studentCount = studentCount;
        this.graph = graph;
    }

    public String getMessage()               { return message; }
    public void setMessage(String message)    { this.message = message; }

    public int getStudentCount()                 { return studentCount; }
    public void setStudentCount(int studentCount) { this.studentCount = studentCount; }

    public GraphPayload getGraph()              { return graph; }
    public void setGraph(GraphPayload graph)    { this.graph = graph; }

    public static UploadResponseBuilder builder() { return new UploadResponseBuilder(); }

    public static class UploadResponseBuilder {
        private String message;
        private int studentCount;
        private GraphPayload graph;

        public UploadResponseBuilder message(String message)       { this.message = message; return this; }
        public UploadResponseBuilder studentCount(int studentCount) { this.studentCount = studentCount; return this; }
        public UploadResponseBuilder graph(GraphPayload graph)     { this.graph = graph; return this; }

        public UploadResponse build() {
            return new UploadResponse(message, studentCount, graph);
        }
    }

    /**
     * Nested payload representing the conflict graph.
     */
    public static class GraphPayload {
        private Map<String, StudentDTO> nodes;
        private Map<String, List<String>> adjacencyList;

        public GraphPayload() {}

        public GraphPayload(Map<String, StudentDTO> nodes, Map<String, List<String>> adjacencyList) {
            this.nodes = nodes;
            this.adjacencyList = adjacencyList;
        }

        public Map<String, StudentDTO> getNodes()                      { return nodes; }
        public void setNodes(Map<String, StudentDTO> nodes)            { this.nodes = nodes; }

        public Map<String, List<String>> getAdjacencyList()                    { return adjacencyList; }
        public void setAdjacencyList(Map<String, List<String>> adjacencyList)   { this.adjacencyList = adjacencyList; }

        public static GraphPayloadBuilder builder() { return new GraphPayloadBuilder(); }

        public static class GraphPayloadBuilder {
            private Map<String, StudentDTO> nodes;
            private Map<String, List<String>> adjacencyList;

            public GraphPayloadBuilder nodes(Map<String, StudentDTO> nodes)                { this.nodes = nodes; return this; }
            public GraphPayloadBuilder adjacencyList(Map<String, List<String>> adjacencyList) { this.adjacencyList = adjacencyList; return this; }

            public GraphPayload build() {
                return new GraphPayload(nodes, adjacencyList);
            }
        }
    }
}
