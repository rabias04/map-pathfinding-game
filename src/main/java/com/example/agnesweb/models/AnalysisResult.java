package com.example.agnesweb.models;

public class AnalysisResult implements Comparable<AnalysisResult> {
    public int id;
    public String algorithm;
    public int mapSize;
    public int cost;

    public AnalysisResult(int id, String algorithm, int mapSize, int cost) {
        this.id = id;
        this.algorithm = algorithm;
        this.mapSize = mapSize;
        this.cost = cost;
    }

    @Override
    public int compareTo(AnalysisResult other) {
        return Integer.compare(this.cost, other.cost);
    }
}