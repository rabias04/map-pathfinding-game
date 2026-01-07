package com.example.agnesweb.controller;

import com.example.agnesweb.algorithms.MazeGrid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class MazeController {

    public static MazeGrid currentMaze;

    private MazeGrid maze;

    @GetMapping("/new-maze")
    public MazeGrid createMaze(@RequestParam(defaultValue = "21") int size) {
        if(size % 2 == 0) size++;
        maze = new MazeGrid(size);
        maze.generateMaze();
        currentMaze = maze;
        return maze;
    }

    @PostMapping("/load")
    public MazeGrid loadMaze(@RequestBody MazeGrid incomingMaze) {
        this.maze = incomingMaze;
        currentMaze = incomingMaze;
        return maze;
    }

    @GetMapping("/solve")
    public MazeGrid solveMaze(@RequestParam String algo) {
        if(currentMaze != null) maze = currentMaze;
        else createMaze(21);

        // --- GÜNCELLEME: A* SEÇENEĞİ EKLENDİ ---
        if(algo.equalsIgnoreCase("bfs")) {
            maze.solveBFS();
        } else if (algo.equalsIgnoreCase("dijkstra")) {
            maze.solveDijkstra();
        } else if (algo.equalsIgnoreCase("astar")) {
            maze.solveAStar();
        }
        // ---------------------------------------

        return maze;
    }
}