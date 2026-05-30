package com.exam.seating.service;

import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Advanced Graph Coloring algorithms for exam seating.
 *
 * Contains:
 *   1. Greedy Coloring       – O(V² + E), simple & fast
 *   2. DSATUR (Saturation)   – O(V² + E), smarter heuristic producing fewer colors
 *
 * DSATUR picks the next vertex with the highest "saturation degree"
 * (number of distinct colors among its neighbours), breaking ties by
 * choosing the vertex with the highest overall degree.  This is
 * widely regarded as one of the best polynomial-time heuristics for
 * graph coloring and often finds the chromatic number on sparse graphs.
 */
@Service
public class GraphColoringService {

    /* ══════════════════════════════════════════════════════
     *  1. GREEDY COLORING  –  O(V² + E)
     * ══════════════════════════════════════════════════════ */
    public ColoringResult greedyColoring(Graph graph) {
        List<String> nodeIds = graph.getNodeIds();
        Map<String, Set<String>> adj = graph.getAdjacencyList();
        Map<String, Integer> colors = new LinkedHashMap<>();
        int maxColor = 0;

        for (String u : nodeIds) {
            Set<Integer> used = new HashSet<>();
            for (String nb : adj.getOrDefault(u, Collections.emptySet())) {
                if (colors.containsKey(nb)) used.add(colors.get(nb));
            }
            int c = 0;
            while (used.contains(c)) c++;
            colors.put(u, c);
            if (c > maxColor) maxColor = c;
        }
        return new ColoringResult(colors, maxColor + 1, true);
    }

    /* ══════════════════════════════════════════════════════
     *  2. DSATUR COLORING  –  O(V² + E)
     *
     *  Algorithm:
     *    1. Start with the vertex of highest degree.
     *    2. Repeat until all vertices colored:
     *       a) Pick the uncolored vertex with the highest
     *          saturation degree (# distinct neighbor colors).
     *       b) Break ties by highest total degree.
     *       c) Assign the smallest available color.
     * ══════════════════════════════════════════════════════ */
    public ColoringResult dsaturColoring(Graph graph) {
        List<String> nodeIds = graph.getNodeIds();
        Map<String, Set<String>> adj = graph.getAdjacencyList();
        int n = nodeIds.size();
        if (n == 0) return new ColoringResult(Collections.emptyMap(), 0, true);

        Map<String, Integer> colors = new LinkedHashMap<>();
        // saturation[v] = set of distinct colors used by coloured neighbours of v
        Map<String, Set<Integer>> saturation = new HashMap<>();
        for (String v : nodeIds) saturation.put(v, new HashSet<>());

        Set<String> uncolored = new LinkedHashSet<>(nodeIds);
        int maxColor = 0;

        while (!uncolored.isEmpty()) {
            // Pick vertex with max saturation; tie-break by degree
            String best = null;
            int bestSat = -1, bestDeg = -1;
            for (String v : uncolored) {
                int sat = saturation.get(v).size();
                int deg = adj.getOrDefault(v, Collections.emptySet()).size();
                if (sat > bestSat || (sat == bestSat && deg > bestDeg)) {
                    best = v; bestSat = sat; bestDeg = deg;
                }
            }

            // Assign smallest available color
            Set<Integer> used = new HashSet<>();
            for (String nb : adj.getOrDefault(best, Collections.emptySet())) {
                if (colors.containsKey(nb)) used.add(colors.get(nb));
            }
            int c = 0;
            while (used.contains(c)) c++;
            colors.put(best, c);
            if (c > maxColor) maxColor = c;

            uncolored.remove(best);

            // Update saturation of uncolored neighbours
            for (String nb : adj.getOrDefault(best, Collections.emptySet())) {
                if (uncolored.contains(nb)) {
                    saturation.get(nb).add(c);
                }
            }
        }

        return new ColoringResult(colors, maxColor + 1, true);
    }

    /* ══════════════════════════════════════════════════════
     *  Conflict counter – verifies 0 conflicts
     * ══════════════════════════════════════════════════════ */
    public int countConflicts(Graph graph, Map<String, Integer> colors) {
        int conflicts = 0;
        Set<String> counted = new HashSet<>();
        for (Map.Entry<String, Set<String>> entry : graph.getAdjacencyList().entrySet()) {
            String u = entry.getKey();
            for (String v : entry.getValue()) {
                String edge = u.compareTo(v) < 0 ? u + "-" + v : v + "-" + u;
                if (!counted.contains(edge)) {
                    counted.add(edge);
                    Integer cu = colors.get(u);
                    Integer cv = colors.get(v);
                    if (cu != null && cv != null && cu.equals(cv)) conflicts++;
                }
            }
        }
        return conflicts;
    }

    /* ══════════════════════════════════════════════════════
     *  Result container
     * ══════════════════════════════════════════════════════ */
    public static class ColoringResult {
        private final Map<String, Integer> colors;
        private final int totalColors;
        private final boolean success;
        private final String error;

        public ColoringResult(Map<String, Integer> colors, int totalColors, boolean success) {
            this(colors, totalColors, success, null);
        }
        public ColoringResult(Map<String, Integer> colors, int totalColors, boolean success, String error) {
            this.colors = colors; this.totalColors = totalColors;
            this.success = success; this.error = error;
        }

        public Map<String, Integer> getColors() { return colors; }
        public int getTotalColors()             { return totalColors; }
        public boolean isSuccess()              { return success; }
        public String getError()                { return error; }
    }
}
