package com.exam.seating.dto;

/**
 * Request body for synthetic data generation.
 */
public class SyntheticRequest {
    private int count = 50;

    public SyntheticRequest() {}

    public SyntheticRequest(int count) {
        this.count = count;
    }

    public int getCount()          { return count; }
    public void setCount(int count) { this.count = count; }
}
