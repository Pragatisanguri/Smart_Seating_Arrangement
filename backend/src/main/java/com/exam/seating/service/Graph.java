package com.exam.seating.service;

import com.exam.seating.model.Student;
import java.util.*;

/**
 * In-memory undirected graph used for exam-conflict modelling.
 *
 * Nodes  = students (keyed by student ID)
 * Edges  = conflicts (same subject, same branch, or both high-risk)
 *
 * This class is NOT a Spring bean – it is created on demand by the service layer.
 */
public class Graph {

    // studentId  → Student data
    private final Map<String, Student> nodes = new LinkedHashMap<>();

    // studentId  → set of conflicting student IDs
    private final Map<String, Set<String>> adjacencyList = new LinkedHashMap<>();

    /* ───────────────────── mutators ───────────────────── */

    public void addNode(String studentId, Student data) {
        if (!nodes.containsKey(studentId)) {
            nodes.put(studentId, data);
            adjacencyList.put(studentId, new LinkedHashSet<>());
        }
    }

    public void addEdge(String u, String v) {
        if (nodes.containsKey(u) && nodes.containsKey(v)) {
            adjacencyList.get(u).add(v);
            adjacencyList.get(v).add(u);   // undirected
        }
    }

    /**
     * Populate the graph from a list of students.
     * Two students are connected (conflict) if they share:
     *   - the same subject   OR
     *   - the same branch    OR
     *   - both have risk == "high"
     */
    public void buildFromStudents(List<Student> students) {
        // 1. Register all nodes
        for (Student s : students) {
            addNode(s.getId(), s);
        }

        // 2. Add conflict edges  O(V^2)
        for (int i = 0; i < students.size(); i++) {
            for (int j = i + 1; j < students.size(); j++) {
                Student s1 = students.get(i);
                Student s2 = students.get(j);

                boolean conflict = false;
                if (s1.getSubject().equalsIgnoreCase(s2.getSubject())) conflict = true;
                if (s1.getBranch().equalsIgnoreCase(s2.getBranch()))   conflict = true;
                if ("high".equalsIgnoreCase(s1.getRisk())
                 && "high".equalsIgnoreCase(s2.getRisk()))            conflict = true;

                if (conflict) {
                    addEdge(s1.getId(), s2.getId());
                }
            }
        }
    }

    /* ───────────────────── accessors ───────────────────── */

    public Map<String, Student> getNodes() {
        return Collections.unmodifiableMap(nodes);
    }

    public Map<String, Set<String>> getAdjacencyList() {
        return Collections.unmodifiableMap(adjacencyList);
    }

    /** Ordered list of node IDs (insertion order preserved). */
    public List<String> getNodeIds() {
        return new ArrayList<>(nodes.keySet());
    }
}
