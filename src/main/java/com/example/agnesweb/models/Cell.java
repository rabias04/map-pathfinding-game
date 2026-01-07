package com.example.agnesweb.models;

public class Cell {
    public int x, y;
    public boolean isWall = true;
    public int cost = 1;
    // Web'e gönderirken sonsuz döngü olmasın diye 'transient' yapıyoruz
    public transient Cell parent;
    public transient boolean visited = false;
    public transient int distance = Integer.MAX_VALUE;

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
    }
}
