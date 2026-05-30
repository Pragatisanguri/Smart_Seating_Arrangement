package com.exam.seating.dto;

import java.util.List;

/**
 * Enhanced request body for seating generation with multi-room support.
 */
public class GenerateRequest {
    private String algorithm = "greedy";  // "greedy" or "dsatur"
    private List<RoomConfig> rooms;       // optional room configs

    public GenerateRequest() {}

    public GenerateRequest(String algorithm) {
        this.algorithm = algorithm;
    }

    public String getAlgorithm()              { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }

    public List<RoomConfig> getRooms()               { return rooms; }
    public void setRooms(List<RoomConfig> rooms)      { this.rooms = rooms; }
}
