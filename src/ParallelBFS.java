import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;

public class ParallelBFS {
    private static final int WHITE = 0;
    private static final int GRAY = 1;

    /*
     * Parallel BFS implementation using ForkJoinPool.
     * It processes each level of the graph in parallel
     */
    public static BFSResult bfs(int[][] graph, int start, int threads, int threshold) {
        final int n = graph.length;
        AtomicIntegerArray color = new AtomicIntegerArray(n);
        int[] distance = new int[n];
        int[] parent = new int[n];

        for (int i = 0; i < n; i++) {
            color.set(i, WHITE);
            distance[i] = Integer.MAX_VALUE;
            parent[i] = -1;
        }

        color.set(start, GRAY);
        distance[start] = 0;

        int[] currentFrontier = new int[n];
        int[] nextFrontier = new int[n];
        currentFrontier[0] = start;
        int currentFrontierSize = 1;

        ForkJoinPool pool = new ForkJoinPool(threads);
        AtomicInteger nextSize = new AtomicInteger(0);

        while (currentFrontierSize > 0) {
            nextSize.set(0);
            pool.invoke(new BFSLevelTask(graph, currentFrontier, nextFrontier, 0, currentFrontierSize,
                    nextSize, color, distance, parent, threshold));

            int[] temp = currentFrontier;
            currentFrontier = nextFrontier;
            nextFrontier = temp;
            currentFrontierSize = nextSize.get();
        }

        pool.shutdown();
        return new BFSResult(distance, parent);
    }

    /*
     * Task for processing a part of the current frontier in parallel.
     */
    private static class BFSLevelTask extends RecursiveAction {
        private final int[][] graph;
        private final int[] currentFrontier, nextFrontier;
        private final int start, end;
        private final AtomicInteger nextSize;
        private final AtomicIntegerArray color;
        private final int[] distance, parent;
        private final int threshold;

        BFSLevelTask(int[][] graph,
                int[] currentFrontier,
                int[] nextFrontier,
                int start,
                int end,
                AtomicInteger nextSize,
                AtomicIntegerArray color,
                int[] distance,
                int[] parent,
                int threshold) {

            this.graph = graph;
            this.currentFrontier = currentFrontier;
            this.nextFrontier = nextFrontier;
            this.start = start;
            this.end = end;
            this.nextSize = nextSize;
            this.color = color;
            this.distance = distance;
            this.parent = parent;
            this.threshold = threshold;
        }

        @Override
        protected void compute() {
            // If task is small enough, process it sequentially
            if (end - start <= threshold) {
                for (int i = start; i < end; i++) {
                    int u = currentFrontier[i];
                    int nextDist = distance[u] + 1;
                    for (int v : graph[u]) {
                        if (color.compareAndSet(v, WHITE, GRAY)) {
                            distance[v] = nextDist;
                            parent[v] = u;
                            int pos = nextSize.getAndIncrement();
                            nextFrontier[pos] = v;
                        }
                    }
                }
            } else {
                // Otherway, split task into two smaller subtasks
                int mid = (start + end) / 2;
                invokeAll(
                        new BFSLevelTask(graph, currentFrontier,
                                nextFrontier, start, mid, nextSize, color, distance,
                                parent, threshold),
                        new BFSLevelTask(graph, currentFrontier, nextFrontier, mid, end, nextSize, color, distance,
                                parent, threshold));
            }
        }
    }
}