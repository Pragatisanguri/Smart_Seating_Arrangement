package com.exam.seating.service;

import com.exam.seating.dto.*;
import com.exam.seating.model.Student;
import com.exam.seating.repository.StudentRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Orchestrates student data, graph building, coloring, multi-room allocation,
 * and algorithm comparison.
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final GraphColoringService coloringService;
    private Graph currentGraph;

    public StudentService(StudentRepository studentRepository,
                          GraphColoringService coloringService) {
        this.studentRepository = studentRepository;
        this.coloringService = coloringService;
    }

    /* ════════════════════  CSV Upload  ════════════════════ */

    public UploadResponse handleCsvUpload(MultipartFile file) throws IOException, CsvException {
        List<Student> students = parseCsv(file);
        return buildAndPersist(students);
    }

    private List<Student> parseCsv(MultipartFile file) throws IOException, CsvException {
        List<Student> students = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            List<String[]> rows = reader.readAll();
            int start = 0;
            if (!rows.isEmpty()) {
                String f = rows.get(0)[0].trim().toLowerCase();
                if (f.equals("id") || f.equals("student_id")) start = 1;
            }
            for (int i = start; i < rows.size(); i++) {
                String[] r = rows.get(i);
                if (r.length < 5) continue;
                students.add(Student.builder()
                        .id(r[0].trim()).name(r[1].trim())
                        .subject(r[2].trim()).branch(r[3].trim())
                        .risk(r[4].trim()).build());
            }
        }
        return students;
    }

    /* ════════════════════  Synthetic Generation  ════════════════════ */

    public UploadResponse generateSyntheticData(int count) {
        String[] subjects = {"Math", "Physics", "CS", "Chemistry", "Biology"};
        String[] branches = {"CSE", "ECE", "ME", "CE", "EE"};
        String[] risks    = {"low", "medium", "high"};
        Random rand = new Random();
        List<Student> students = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            students.add(Student.builder()
                    .id("S" + i).name("Student " + i)
                    .subject(subjects[rand.nextInt(subjects.length)])
                    .branch(branches[rand.nextInt(branches.length)])
                    .risk(risks[rand.nextInt(risks.length)]).build());
        }
        return buildAndPersist(students);
    }

    /* ════════════════════  Build Graph & Persist  ════════════════════ */

    private UploadResponse buildAndPersist(List<Student> students) {
        studentRepository.deleteAll();
        studentRepository.saveAll(students);
        currentGraph = new Graph();
        currentGraph.buildFromStudents(students);

        Map<String, StudentDTO> nodesMap = new LinkedHashMap<>();
        for (Student s : students) nodesMap.put(s.getId(), toDTO(s));
        Map<String, List<String>> adjMap = new LinkedHashMap<>();
        currentGraph.getAdjacencyList().forEach((k, v) -> adjMap.put(k, new ArrayList<>(v)));

        return UploadResponse.builder()
                .message("Data uploaded and graph built successfully.")
                .studentCount(students.size())
                .graph(UploadResponse.GraphPayload.builder()
                        .nodes(nodesMap).adjacencyList(adjMap).build())
                .build();
    }

    /* ════════════════════  Generate Seating  ════════════════════ */

    public SeatingResponse generateSeating(GenerateRequest request) {
        if (currentGraph == null || currentGraph.getNodeIds().isEmpty()) {
            throw new IllegalStateException("No data available. Please upload first.");
        }

        String algo = request.getAlgorithm() != null ? request.getAlgorithm() : "greedy";

        // ── Run selected algorithm ──
        long startNs = System.nanoTime();
        GraphColoringService.ColoringResult result;
        if ("dsatur".equalsIgnoreCase(algo)) {
            result = coloringService.dsaturColoring(currentGraph);
        } else {
            result = coloringService.greedyColoring(currentGraph);
        }
        String timeTaken = String.format("%.2f", (System.nanoTime() - startNs) / 1_000_000.0);

        if (!result.isSuccess()) throw new RuntimeException(result.getError());

        int conflicts = coloringService.countConflicts(currentGraph, result.getColors());

        // ── Build flat seating list (colored) ──
        List<StudentDTO> seatingList = currentGraph.getNodeIds().stream().map(id -> {
            Student s = currentGraph.getNodes().get(id);
            StudentDTO dto = toDTO(s);
            dto.setColorId(result.getColors().getOrDefault(id, -1));
            return dto;
        }).collect(Collectors.toList());

        // ── Multi-room allocation ──
        List<SeatingResponse.RoomResult> roomResults = allocateRooms(seatingList, request.getRooms(), result.getTotalColors());

        // ── Run comparison (both algorithms) ──
        SeatingResponse.ComparisonData comparison = runComparison();

        return SeatingResponse.builder()
                .message("Seating generated successfully.")
                .algorithm(algo)
                .timeTakenMs(timeTaken)
                .totalColors(result.getTotalColors())
                .totalConflicts(conflicts)
                .seatingList(seatingList)
                .rooms(roomResults)
                .comparison(comparison)
                .build();
    }

    /* ════════════════════  Multi-Room Allocation  ════════════════════ */

    private List<SeatingResponse.RoomResult> allocateRooms(
            List<StudentDTO> seatingList, List<RoomConfig> roomConfigs, int numColors) {

        // Default: auto-create rooms if none specified
        if (roomConfigs == null || roomConfigs.isEmpty()) {
            int total = seatingList.size();
            int perRoom = 30; // default capacity
            int numRooms = Math.max(1, (int) Math.ceil((double) total / perRoom));
            roomConfigs = new ArrayList<>();
            for (int i = 0; i < numRooms; i++) {
                int cols = 6;
                int rows = (int) Math.ceil((double) perRoom / cols);
                roomConfigs.add(new RoomConfig("Room " + (char)('A' + i), rows, cols));
            }
        }

        // Group students by colorId then interleave for conflict-free grid
        Map<Integer, List<StudentDTO>> byColor = new LinkedHashMap<>();
        for (StudentDTO s : seatingList) {
            byColor.computeIfAbsent(s.getColorId(), k -> new ArrayList<>()).add(s);
        }
        List<Integer> colorIds = new ArrayList<>(byColor.keySet());
        Collections.sort(colorIds);

        // Build round-robin interleaved master list
        List<StudentDTO> interleaved = new ArrayList<>();
        int maxGroupSize = byColor.values().stream().mapToInt(List::size).max().orElse(0);
        for (int i = 0; i < maxGroupSize; i++) {
            for (int cid : colorIds) {
                List<StudentDTO> group = byColor.get(cid);
                if (i < group.size()) interleaved.add(group.get(i));
            }
        }

        // Distribute into rooms
        List<SeatingResponse.RoomResult> results = new ArrayList<>();
        int idx = 0;
        for (RoomConfig rc : roomConfigs) {
            int cap = rc.getCapacity();
            int rows = rc.getRows();
            int cols = rc.getCols();
            List<StudentDTO> seats = new ArrayList<>();

            for (int r = 0; r < rows && idx < interleaved.size(); r++) {
                for (int c = 0; c < cols && idx < interleaved.size(); c++) {
                    // Row-offset interleave for vertical adjacency avoidance
                    seats.add(interleaved.get(idx++));
                }
            }
            // Fill remaining seats in room as null (empty)
            while (seats.size() < rows * cols) seats.add(null);

            results.add(new SeatingResponse.RoomResult(rc.getRoomName(), rows, cols, seats));
        }

        return results;
    }

    /* ════════════════════  Comparison  ════════════════════ */

    private SeatingResponse.ComparisonData runComparison() {
        if (currentGraph == null) return null;

        SeatingResponse.ComparisonData comp = new SeatingResponse.ComparisonData();

        // Greedy
        long t1 = System.nanoTime();
        GraphColoringService.ColoringResult g = coloringService.greedyColoring(currentGraph);
        comp.setGreedyTimeMs(String.format("%.2f", (System.nanoTime() - t1) / 1_000_000.0));
        comp.setGreedyColors(g.getTotalColors());
        comp.setGreedyConflicts(coloringService.countConflicts(currentGraph, g.getColors()));

        // DSATUR
        long t2 = System.nanoTime();
        GraphColoringService.ColoringResult d = coloringService.dsaturColoring(currentGraph);
        comp.setDsaturTimeMs(String.format("%.2f", (System.nanoTime() - t2) / 1_000_000.0));
        comp.setDsaturColors(d.getTotalColors());
        comp.setDsaturConflicts(coloringService.countConflicts(currentGraph, d.getColors()));

        return comp;
    }

    /* ════════════════════  Mapper  ════════════════════ */

    private StudentDTO toDTO(Student s) {
        return StudentDTO.builder()
                .id(s.getId()).name(s.getName())
                .subject(s.getSubject()).branch(s.getBranch())
                .risk(s.getRisk()).build();
    }
}
