package com.exam.seating.dto;

import java.util.List;

/**
 * Room configuration for multi-room seating.
 */
public class RoomConfig {
    private String roomName;
    private int rows;
    private int cols;
    private int capacity; // auto-calculated as rows * cols if not set

    public RoomConfig() {}
    public RoomConfig(String roomName, int rows, int cols) {
        this.roomName = roomName;
        this.rows = rows;
        this.cols = cols;
        this.capacity = rows * cols;
    }

    public String getRoomName()             { return roomName; }
    public void setRoomName(String n)       { this.roomName = n; }
    public int getRows()                    { return rows; }
    public void setRows(int r)              { this.rows = r; }
    public int getCols()                    { return cols; }
    public void setCols(int c)              { this.cols = c; }
    public int getCapacity()                { return capacity > 0 ? capacity : rows * cols; }
    public void setCapacity(int cap)        { this.capacity = cap; }
}
