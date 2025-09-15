package org.example;

import java.util.*;

public class Main {
    static final Random rng = new Random();

    public static void shuffleSortKey(List<Integer> arr) {
        int n = arr.size();
        long[] keys = new long[n];
        for (int i = 0; i < n; i++) keys[i] = rng.nextLong();
        Integer[] idx = new Integer[n];
        for (int i = 0; i < n; i++) idx[i] = i;
        Arrays.sort(idx, (i, j) -> Long.compare(keys[i], keys[j]));
        List<Integer> copy = new ArrayList<>(arr);
        for (int k = 0; k < n; k++) arr.set(k, copy.get(idx[k]));
    }

    public static void shuffleRandomSwaps(List<Integer> arr, int swaps) {
        int n = arr.size();
        for (int k = 0; k < swaps; k++) {
            int i = rng.nextInt(n);
            int j = rng.nextInt(n);
            Collections.swap(arr, i, j);
        }
    }

    public static void fisherYates(List<Integer> arr) {
        for (int i = arr.size() - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            Collections.swap(arr, i, j);
        }
    }

    public static List<Integer> makeArray(int n) {
        List<Integer> a = new ArrayList<>(n);
        for (int i = 0; i < n; i++) a.add(i);
        return a;
    }

    public static long timeShuffle(Runnable r) {
        long t0 = System.currentTimeMillis();
        r.run();
        return System.currentTimeMillis() - t0;
    }

    public static void main(String[] args) {
        int[] sizes = {100, 1000, 10000, 100000};
        for (int n : sizes) {
            System.out.println("Array size: " + n);
            for (int trial = 1; trial <= 4; trial++) {
                List<Integer> a1 = makeArray(n);
                long t1 = timeShuffle(() -> shuffleSortKey(a1));
                System.out.println("  Trial " + trial + " sort-key: " + t1 + " ms");

                List<Integer> a2 = makeArray(n);
                long t2 = timeShuffle(() -> shuffleRandomSwaps(a2, n));
                System.out.println("  Trial " + trial + " random-swaps: " + t2 + " ms");

                List<Integer> a3 = makeArray(n);
                long t3 = timeShuffle(() -> fisherYates(a3));
                System.out.println("  Trial " + trial + " fisher-yates: " + t3 + " ms");
            }
            System.out.println("-----------------------------------");
        }
    }
}