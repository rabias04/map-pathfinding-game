package com.example.agnesweb.algorithms;

import java.util.*;

public class MazeGrid {
    public int size;
    public Cell[][] grid;
    public List<Cell> path;
    public int solutionCost;
    public List<Cell> visitedOrder;

    public static class Cell {
        public int x, y;
        public boolean isWall;
        public boolean visited;
        public int cost;     // 1: Çimen, 2: Çamur
        public int distance;
        public Cell parent;

        public Cell(int x, int y) {
            this.x = x; this.y = y;
            this.cost = 1;
            this.distance = Integer.MAX_VALUE;
        }
    }

    public MazeGrid(int size) {
        this.size = size;
        this.grid = new Cell[size][size];
        this.visitedOrder = new ArrayList<>();
        this.path = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = new Cell(i, j);
            }
        }
    }

    // --- HARİTA OLUŞTURMA ---
    public void generateMaze() {
        // 1. Önce her yeri duvar yap
        for (int i = 0; i < size; i++) for (int j = 0; j < size; j++) grid[i][j].isWall = true;

        // 2. Garantili TEK YOL oluştur (Çözülebilirlik garantisi için)
        Stack<Cell> stack = new Stack<>();
        Cell start = grid[0][0];
        start.isWall = false;
        stack.push(start);
        Random rand = new Random();

        while (!stack.isEmpty()) {
            Cell current = stack.peek();
            List<Cell> neighbors = getUnvisitedWallNeighbors(current);

            if (!neighbors.isEmpty()) {
                Cell next = neighbors.get(rand.nextInt(neighbors.size()));
                grid[(current.x + next.x) / 2][(current.y + next.y) / 2].isWall = false;
                next.isWall = false;
                stack.push(next);
            } else {
                stack.pop();
            }
        }

        // Çıkışı aç
        grid[size-1][size-1].isWall = false;

        // 3. --- KRİTİK DEĞİŞİKLİK: DUVARLARI SEYRELT ---
        // Labirenti "dar koridor" olmaktan çıkarıp "açık araziye" dönüştürüyoruz.
        addMorePaths();

        // 4. Çamur ekle
        addMud();
    }

    // Bu metod duvarların %40'ını rastgele yıkarak BİR SÜRÜ YOL ihtimali doğurur.
    private void addMorePaths() {
        Random r = new Random();
        // Kenarlar hariç (i=1, size-1) içerdeki duvarlara bak
        for(int i=1; i < size-1; i++) {
            for(int j=1; j < size-1; j++) {
                // Eğer burası duvarsa, %40 ihtimalle kırıp yol yap
                if(grid[i][j].isWall && r.nextInt(100) < 40) {
                    grid[i][j].isWall = false;
                }
            }
        }
    }

    private List<Cell> getUnvisitedWallNeighbors(Cell c) {
        List<Cell> list = new ArrayList<>();
        int[][] dirs = {{0, -2}, {0, 2}, {-2, 0}, {2, 0}};

        for (int[] d : dirs) {
            int nx = c.x + d[0];
            int ny = c.y + d[1];
            if (nx >= 0 && nx < size && ny >= 0 && ny < size) {
                if (grid[nx][ny].isWall) {
                    list.add(grid[nx][ny]);
                }
            }
        }
        return list;
    }

    private void addMud() {
        Random r = new Random();
        for(int i=0; i<size; i++) for(int j=0; j<size; j++) {
            // Yollara %25 ihtimalle çamur (maliyetli yol) ekle
            if(!grid[i][j].isWall && r.nextInt(100) < 25) {
                grid[i][j].cost = 2;
            }
        }
    }

    // --- TEMİZLİK ---
    public void reset() {
        for(int i=0; i<size; i++) for(int j=0; j<size; j++) {
            grid[i][j].visited = false;
            grid[i][j].parent = null;
            grid[i][j].distance = Integer.MAX_VALUE;
        }
        path.clear();
        visitedOrder.clear();
        solutionCost = 0;
    }

    // --- 1. BFS ---
    public void solveBFS() {
        reset();
        Queue<Cell> queue = new LinkedList<>();
        Cell start = grid[0][0]; Cell end = grid[size-1][size-1];
        start.visited = true; start.distance = 0; queue.add(start);

        while(!queue.isEmpty()) {
            Cell current = queue.poll();
            visitedOrder.add(current);
            if(current == end) { reconstructPath(end); return; }

            int[][] dirs = {{0,1},{1,0},{0,-1},{-1,0}};
            for(int[] d : dirs) {
                int nx = current.x + d[0], ny = current.y + d[1];
                if(nx>=0 && nx<size && ny>=0 && ny<size) {
                    Cell neighbor = grid[nx][ny];
                    if(!neighbor.isWall && !neighbor.visited) {
                        neighbor.visited = true; neighbor.parent = current;
                        neighbor.distance = current.distance + 1;
                        queue.add(neighbor);
                    }
                }
            }
        }
    }

    // --- 2. DIJKSTRA ---
    public void solveDijkstra() {
        reset();
        PriorityQueue<Cell> pq = new PriorityQueue<>(Comparator.comparingInt(c -> c.distance));
        Cell start = grid[0][0]; Cell end = grid[size-1][size-1];
        start.distance = 0; pq.add(start);

        while(!pq.isEmpty()) {
            Cell current = pq.poll();
            visitedOrder.add(current);
            if(current == end) { reconstructPath(end); return; }

            int[][] dirs = {{0,1},{1,0},{0,-1},{-1,0}};
            for(int[] d : dirs) {
                int nx = current.x + d[0], ny = current.y + d[1];
                if(nx>=0 && nx<size && ny>=0 && ny<size) {
                    Cell neighbor = grid[nx][ny];
                    if(!neighbor.isWall) {
                        int newDist = current.distance + neighbor.cost;
                        if(newDist < neighbor.distance) {
                            neighbor.distance = newDist; neighbor.parent = current;
                            pq.add(neighbor);
                        }
                    }
                }
            }
        }
    }

    // --- 3. DFS ---
    public void solveDFS() {
        reset();
        Stack<Cell> stack = new Stack<>();
        Cell start = grid[0][0]; Cell end = grid[size-1][size-1];
        stack.push(start); start.visited = true; start.distance = 0;

        boolean found = false;
        Cell finalCell = null;

        while(!stack.isEmpty()) {
            Cell current = stack.pop();
            visitedOrder.add(current);
            if(current == end) { found = true; finalCell = current; break; }

            int[][] dirs = {{0,1},{1,0},{0,-1},{-1,0}};
            for(int[] d : dirs) {
                int nx = current.x + d[0], ny = current.y + d[1];
                if(nx>=0 && nx<size && ny>=0 && ny<size) {
                    Cell neighbor = grid[nx][ny];
                    if(!neighbor.isWall && !neighbor.visited) {
                        neighbor.visited = true; neighbor.parent = current;
                        stack.push(neighbor);
                    }
                }
            }
        }
        if(found) reconstructPath(finalCell);
    }

    // --- 4. A* (A-Star) ---
    public void solveAStar() {
        reset();
        Cell start = grid[0][0]; Cell end = grid[size-1][size-1];
        PriorityQueue<Cell> pq = new PriorityQueue<>(Comparator.comparingInt(
                c -> c.distance + (Math.abs(c.x - end.x) + Math.abs(c.y - end.y))
        ));
        start.distance = 0; pq.add(start);

        while (!pq.isEmpty()) {
            Cell current = pq.poll();
            visitedOrder.add(current);
            if (current == end) { reconstructPath(end); return; }

            int[][] dirs = {{0,1}, {1,0}, {0,-1}, {-1,0}};
            for (int[] d : dirs) {
                int nx = current.x + d[0], ny = current.y + d[1];
                if (nx >= 0 && nx < size && ny >= 0 && ny < size) {
                    Cell neighbor = grid[nx][ny];
                    if (!neighbor.isWall) {
                        int newDist = current.distance + neighbor.cost;
                        if (newDist < neighbor.distance) {
                            neighbor.distance = newDist; neighbor.parent = current;
                            pq.add(neighbor);
                        }
                    }
                }
            }
        }
    }

    public void reconstructPath(Cell end) {
        Cell step = end;
        while(step != null) {
            path.add(step);
            solutionCost += step.cost;
            step = step.parent;
        }
        Collections.reverse(path);
    }
}