package com.exam.seating.dto;

import java.util.List;
import java.util.Map;

/**
 * Enhanced response with multi-room seating, analytics, and comparison data.
 */
public class SeatingResponse {
    private String message;
    private String algorithm;
    private String timeTakenMs;
    private int totalColors;
    private int totalConflicts;
    private List<StudentDTO> seatingList;
    private List<RoomResult> rooms;
    private ComparisonData comparison;

    public SeatingResponse() {}

    // Getters & Setters
    public String getMessage()                    { return message; }
    public void setMessage(String m)              { this.message = m; }
    public String getAlgorithm()                  { return algorithm; }
    public void setAlgorithm(String a)            { this.algorithm = a; }
    public String getTimeTakenMs()                { return timeTakenMs; }
    public void setTimeTakenMs(String t)           { this.timeTakenMs = t; }
    public int getTotalColors()                   { return totalColors; }
    public void setTotalColors(int c)             { this.totalColors = c; }
    public int getTotalConflicts()                { return totalConflicts; }
    public void setTotalConflicts(int c)          { this.totalConflicts = c; }
    public List<StudentDTO> getSeatingList()       { return seatingList; }
    public void setSeatingList(List<StudentDTO> l) { this.seatingList = l; }
    public List<RoomResult> getRooms()             { return rooms; }
    public void setRooms(List<RoomResult> r)       { this.rooms = r; }
    public ComparisonData getComparison()          { return comparison; }
    public void setComparison(ComparisonData c)    { this.comparison = c; }

    public static SeatingResponseBuilder builder() { return new SeatingResponseBuilder(); }

    public static class SeatingResponseBuilder {
        private final SeatingResponse obj = new SeatingResponse();
        public SeatingResponseBuilder message(String m)             { obj.message = m; return this; }
        public SeatingResponseBuilder algorithm(String a)           { obj.algorithm = a; return this; }
        public SeatingResponseBuilder timeTakenMs(String t)         { obj.timeTakenMs = t; return this; }
        public SeatingResponseBuilder totalColors(int c)            { obj.totalColors = c; return this; }
        public SeatingResponseBuilder totalConflicts(int c)         { obj.totalConflicts = c; return this; }
        public SeatingResponseBuilder seatingList(List<StudentDTO> l) { obj.seatingList = l; return this; }
        public SeatingResponseBuilder rooms(List<RoomResult> r)     { obj.rooms = r; return this; }
        public SeatingResponseBuilder comparison(ComparisonData c)  { obj.comparison = c; return this; }
        public SeatingResponse build()                              { return obj; }
    }

    /**
     * One room's worth of seating data.
     */
    public static class RoomResult {
        private String roomName;
        private int rows;
        private int cols;
        private List<StudentDTO> seats; // ordered row-major; null entries = empty seat

        public RoomResult() {}
        public RoomResult(String roomName, int rows, int cols, List<StudentDTO> seats) {
            this.roomName = roomName; this.rows = rows; this.cols = cols; this.seats = seats;
        }

        public String getRoomName()             { return roomName; }
        public void setRoomName(String n)       { this.roomName = n; }
        public int getRows()                    { return rows; }
        public void setRows(int r)              { this.rows = r; }
        public int getCols()                    { return cols; }
        public void setCols(int c)              { this.cols = c; }
        public List<StudentDTO> getSeats()       { return seats; }
        public void setSeats(List<StudentDTO> s) { this.seats = s; }
    }

    /**
     * Side-by-side comparison between Greedy and DSATUR.
     */
    public static class ComparisonData {
        private String greedyTimeMs;
        private int greedyColors;
        private int greedyConflicts;
        private String dsaturTimeMs;
        private int dsaturColors;
        private int dsaturConflicts;

        public ComparisonData() {}

        public String getGreedyTimeMs()          { return greedyTimeMs; }
        public void setGreedyTimeMs(String t)    { this.greedyTimeMs = t; }
        public int getGreedyColors()             { return greedyColors; }
        public void setGreedyColors(int c)       { this.greedyColors = c; }
        public int getGreedyConflicts()          { return greedyConflicts; }
        public void setGreedyConflicts(int c)    { this.greedyConflicts = c; }
        public String getDsaturTimeMs()          { return dsaturTimeMs; }
        public void setDsaturTimeMs(String t)    { this.dsaturTimeMs = t; }
        public int getDsaturColors()             { return dsaturColors; }
        public void setDsaturColors(int c)       { this.dsaturColors = c; }
        public int getDsaturConflicts()          { return dsaturConflicts; }
        public void setDsaturConflicts(int c)    { this.dsaturConflicts = c; }
    }
}
