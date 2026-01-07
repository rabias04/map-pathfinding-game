package com.example.agnesweb.controller;

import com.example.agnesweb.algorithms.AlgoHelper;
import com.example.agnesweb.algorithms.MazeGrid;
import com.example.agnesweb.models.AnalysisResult;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/analysis")
@CrossOrigin
public class AnalysisController {

    @GetMapping("/run")
    public Map<String, Object> runAnalysis(@RequestParam(defaultValue = "21") int size) {

        MazeGrid maze;
        if (MazeController.currentMaze != null) {
            maze = MazeController.currentMaze;
        } else {
            if (size % 2 == 0) size++;
            maze = new MazeGrid(size);
            maze.generateMaze();
            MazeController.currentMaze = maze;
        }

        List<AnalysisResult> results = new ArrayList<>();
        AlgoHelper.BSTNode bstRoot = null;

        // 1. BFS
        maze.solveBFS();
        results.add(new AnalysisResult(1, "BFS (Genişlik Öncelikli)", maze.size, maze.solutionCost));

        // 2. DIJKSTRA
        maze.solveDijkstra();
        results.add(new AnalysisResult(2, "Dijkstra (Maliyet Odaklı)", maze.size, maze.solutionCost));

        // 3. DFS
        maze.solveDFS();
        results.add(new AnalysisResult(3, "DFS (Derinlik Öncelikli)", maze.size, maze.solutionCost));

        // --- 4. YENİ: A* (A-STAR) ---
        maze.solveAStar();
        results.add(new AnalysisResult(4, "A* (Akıllı Sezgisel)", maze.size, maze.solutionCost));
        // ----------------------------

        // SIRALAMA (MergeSort + QuickSort)
        AlgoHelper.mergeSort(results, results.size());
        if (results.size() > 1) AlgoHelper.quickSort(results, 0, results.size() - 1);

        // AĞAÇ ve ARAMA
        for(AnalysisResult r : results) bstRoot = AlgoHelper.insertBST(bstRoot, r);
        int searchIndex = AlgoHelper.binarySearch(results, 50);

        Map<String, Object> response = new HashMap<>();
        response.put("maze", maze);
        response.put("data", results);
        response.put("message", "Analiz Tamamlandı: BFS, Dijkstra, DFS ve A* yarıştı.");

        return response;
    }
}