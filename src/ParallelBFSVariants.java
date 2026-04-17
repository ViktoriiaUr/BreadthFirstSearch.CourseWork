import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicIntegerArray;

/*
 * Different versions of the parallel BFS algorithm to compare their performance
 */
public class ParallelBFSVariants {
    private static final int WHITE = 0;
    private static final int GRAY = 1;

    /*
     * Runs the parallel BFS implementation based on the ForkJoin framework
     */
    public static BFSResult forkJoinBFS(int[][] graph, int start, int threads, int threshold) {
        return ParallelBFS.bfs(graph, start, threads, threshold);
    }

    /*
     * Parallel BFS implementation using a Fixed Thread Pool.
     * Uses two separate queues for the current and next levels
     */
    public static BFSResult fixedThreadPoolBFS(int[][] graph, int start, int threads) {
        int n = graph.length;

        AtomicIntegerArray color = new AtomicIntegerArray(n);
        int[] distance = new int[n];
        int[] parent = new int[n];

        for (int i = 0; i < n; i++) {
            color.set(i, WHITE);
            distance[i] = Integer.MAX_VALUE;
            parent[i] = -1;
        }

        ExecutorService pool = Executors.newFixedThreadPool(threads);

        ConcurrentLinkedQueue<Integer> current = new ConcurrentLinkedQueue<>();
        ConcurrentLinkedQueue<Integer> next = new ConcurrentLinkedQueue<>();

        current.add(start);
        color.set(start, GRAY);
        distance[start] = 0;

        while (!current.isEmpty()) {
            List<Future<?>> tasks = new ArrayList<>();

            final ConcurrentLinkedQueue<Integer> currentSnapshot = current;
            final ConcurrentLinkedQueue<Integer> nextSnapshot = next;

            while (!currentSnapshot.isEmpty()) {
                Integer u = currentSnapshot.poll();
                if (u == null)
                    continue;

                tasks.add(pool.submit(() -> {
                    int nextDist = distance[u] + 1;

                    for (int v : graph[u]) {
                        if (color.compareAndSet(v, WHITE, GRAY)) {
                            distance[v] = nextDist;
                            parent[v] = u;
                            nextSnapshot.add(v);
                        }
                    }
                }));
            }

            waitAll(tasks);

            current = next;
            next = new ConcurrentLinkedQueue<>();
        }

        pool.shutdown();

        return new BFSResult(distance, parent);
    }

    /*
     * Parallel BFS implementation using a Single Shared Queue.
     * Tasks are submitted for nodes level by level
     */
    public static BFSResult singleQueueBFS(int[][] graph, int start, int threads) {
        int n = graph.length;

        AtomicIntegerArray color = new AtomicIntegerArray(n);
        int[] distance = new int[n];
        int[] parent = new int[n];

        for (int i = 0; i < n; i++) {
            color.set(i, WHITE);
            distance[i] = Integer.MAX_VALUE;
            parent[i] = -1;
        }

        ConcurrentLinkedQueue<Integer> queue = new ConcurrentLinkedQueue<>();
        queue.add(start);

        color.set(start, GRAY);
        distance[start] = 0;

        ExecutorService pool = Executors.newFixedThreadPool(threads);

        while (!queue.isEmpty()) {
            List<Future<?>> futures = new ArrayList<>();

            int levelSize = queue.size();

            for (int i = 0; i < levelSize; i++) {
                int u = queue.poll();
                if (u == -1)
                    continue;

                final int node = u;

                futures.add(pool.submit(() -> {
                    int nextDist = distance[node] + 1;

                    for (int v : graph[node]) {
                        if (color.compareAndSet(v, WHITE, GRAY)) {
                            distance[v] = nextDist;
                            parent[v] = node;
                            queue.add(v);
                        }
                    }
                }));
            }

            waitAll(futures);
        }

        pool.shutdown();

        return new BFSResult(distance, parent);
    }

    private static void waitAll(List<Future<?>> futures) {
        for (Future<?> f : futures) {
            try {
                f.get();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}