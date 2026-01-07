package com.example.agnesweb.algorithms;

import com.example.agnesweb.models.AnalysisResult;
import java.util.ArrayList;
import java.util.List;

public class AlgoHelper {

    // --- 1. SIRALAMA: QUICKSORT (Maliyete Göre) ---
    public static void quickSort(List<AnalysisResult> list, int low, int high) {
        if (low < high) {
            int pi = partition(list, low, high);
            quickSort(list, low, pi - 1);
            quickSort(list, pi + 1, high);
        }
    }
    private static int partition(List<AnalysisResult> list, int low, int high) {
        int pivot = list.get(high).cost;
        int i = (low - 1);
        for (int j = low; j < high; j++) {
            if (list.get(j).cost < pivot) {
                i++;
                AnalysisResult temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
            }
        }
        AnalysisResult temp = list.get(i + 1);
        list.set(i + 1, list.get(high));
        list.set(high, temp);
        return i + 1;
    }

    // --- 2. SIRALAMA: MERGESORT (ID'ye Göre) ---
    public static void mergeSort(List<AnalysisResult> list, int n) {
        if (n < 2) return;
        int mid = n / 2;
        List<AnalysisResult> l = new ArrayList<>(list.subList(0, mid));
        List<AnalysisResult> r = new ArrayList<>(list.subList(mid, n));

        mergeSort(l, mid);
        mergeSort(r, n - mid);
        merge(list, l, r, mid, n - mid);
    }
    private static void merge(List<AnalysisResult> a, List<AnalysisResult> l, List<AnalysisResult> r, int left, int right) {
        int i = 0, j = 0, k = 0;
        while (i < left && j < right) {
            if (l.get(i).id <= r.get(j).id) a.set(k++, l.get(i++));
            else a.set(k++, r.get(j++));
        }
        while (i < left) a.set(k++, l.get(i++));
        while (j < right) a.set(k++, r.get(j++));
    }

    // --- 3. ARAMA: BINARY SEARCH (Maliyet Ara) ---
    public static int binarySearch(List<AnalysisResult> list, int targetCost) {
        int left = 0, right = list.size() - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            if (list.get(mid).cost == targetCost) return mid;
            if (list.get(mid).cost < targetCost) left = mid + 1;
            else right = mid - 1;
        }
        return -1;
    }

    // --- 4. AĞAÇ: BINARY SEARCH TREE (BST) ---
    public static class BSTNode {
        AnalysisResult data;
        BSTNode left, right;
        public BSTNode(AnalysisResult data) { this.data = data; }
    }

    public static BSTNode insertBST(BSTNode root, AnalysisResult data) {
        if (root == null) return new BSTNode(data);
        if (data.cost < root.data.cost) root.left = insertBST(root.left, data);
        else if (data.cost > root.data.cost) root.right = insertBST(root.right, data);
        return root;
    }
}