package org.example.jmh;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.*;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@State(Scope.Thread)
@Fork(value = 1, warmups = 1)
@Warmup(iterations = 1)
@Measurement(iterations = 4)
public class ShuffleBenchmark {
    @Param({"100", "1000", "10000", "100000"})
    public int n;

    List<Integer> base;
    Random rng;

    @Setup(Level.Trial)
    public void setup() {
        base = new ArrayList<>(n);
        for (int i = 0; i < n; i++) base.add(i);
        rng = new Random(42);
    }

    private List<Integer> copy() {
        return new ArrayList<>(base);
    }

    @Benchmark
    @Timeout(time = 5, timeUnit = TimeUnit.SECONDS)
    public void sortKey(Blackhole bh) {
        List<Integer> a = copy();
        int m = a.size();
        long[] keys = new long[m];
        for (int i = 0; i < m; i++) keys[i] = rng.nextLong();
        Integer[] idx = new Integer[m];
        for (int i = 0; i < m; i++) idx[i] = i;
        Arrays.sort(idx, (i, j) -> Long.compare(keys[i], keys[j]));
        List<Integer> b = new ArrayList<>(a);
        for (int k = 0; k < m; k++) a.set(k, b.get(idx[k]));
        bh.consume(a.get(m - 1));
    }

    @Benchmark
    @Timeout(time = 5, timeUnit = TimeUnit.SECONDS)
    public void randomSwaps_n(Blackhole bh) {
        List<Integer> a = copy();
        for (int k = 0; k < n; k++) {
            int i = rng.nextInt(n);
            int j = rng.nextInt(n);
            Collections.swap(a, i, j);
        }
        bh.consume(a.get(0));
    }

    @Benchmark
    @Timeout(time = 5, timeUnit = TimeUnit.SECONDS)
    public void fisherYates(Blackhole bh) {
        List<Integer> a = copy();
        for (int i = a.size() - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            Collections.swap(a, i, j);
        }
        bh.consume(a.get(a.size() >>> 1));
    }
}