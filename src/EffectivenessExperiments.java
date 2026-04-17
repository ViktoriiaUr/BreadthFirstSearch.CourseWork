import java.util.Arrays;
import java.util.Random;

public class EffectivenessExperiments {
    private static final int START_VERTEX = 0;
    private static final int MEASURE_RUNS = 20;
    private static final long RANDOM_SEED = 42;

    @FunctionalInterface
    interface BFSRunner {
        void run(int[][] graph);
    }

    public static void main(String[] args) {
        runGraphSizeExperiment();
        runThreadExperiment();
        runPoolCompSizeExperiment();
        runPoolCompThreadExperiment();
    }

    /*
     * Compares sequential vs parallel performance across graphs with n vertices
     */
    private static void runGraphSizeExperiment() {
        System.out.println("\nGRAPH SIZE EXPERIMENT");

        int[] graphSizes = { 100_000, 400_000, 600_000, 800_000, 1_000_000, 1_200_000, 1_400_000,
                1_600_000, 1_800_000, 2_000_000 };

        int[][] configs = {
                { 4, 64 },
                { 8, 128 },
                { 12, 256 },
                { 16, 512 },
                { 24, 512 },
                { 32, 1024 },
                { 64, 2048 },
                { 128, 4096 }
        };

        System.out.printf("%12s %12s", "N", "Seq(ms)");

        for (int[] cfg : configs) {
            String header = String.format("T=%d, TH=%d", cfg[0], cfg[1]);
            System.out.printf(" | %14s", header);
        }
        System.out.println();

        for (int n : graphSizes) {
            int[][] graph = GraphGenerator.generate(n, new Random(RANDOM_SEED));

            validateImplementation(graph, 128, 50);

            long[] parTimes = new long[configs.length];

            for (int i = 0; i < configs.length; i++) {
                int threads = configs[i][0];
                int threshold = configs[i][1];

                parTimes[i] = measure(graph,
                        g -> ParallelBFS.bfs(g, START_VERTEX, threads, threshold));
            }
            long seq = measure(graph, g -> SequentialBFS.bfs(g, START_VERTEX));

            System.out.printf("%12d %12d", n, seq);

            for (int i = 0; i < configs.length; i++) {
                double speedup = (double) seq / parTimes[i];
                System.out.printf(" | %4d ms (%.2f)", parTimes[i], speedup);
            }

            System.out.println();
        }
    }

    /*
     * Compares parallel performance across different threads and threshold values
     */
    private static void runThreadExperiment() {
        System.out.println("\nTHREAD EXPERIMENT");

        int n = 1_600_000;
        int[] threadsSet = { 4, 8, 16, 32, 64, 128, 256, 512 };
        int[] multipliers = { 2, 5, 10, 50, 100, 1000 };

        System.out.printf("%12s %12s", "Threads", "Seq(ms)");

        for (int m : multipliers) {
            String header = String.format("TH=%dx", m);
            System.out.printf(" | %14s", header);
        }
        System.out.println();

        int[][] graph = GraphGenerator.generate(n, new Random(RANDOM_SEED));

        validateImplementation(graph, 128, 50);

        long[][] parTimes = new long[threadsSet.length][multipliers.length];

        for (int i = 0; i < threadsSet.length; i++) {
            int threads = threadsSet[i];

            for (int j = 0; j < multipliers.length; j++) {
                int threshold = threads * multipliers[j];

                parTimes[i][j] = measure(graph,
                        g -> ParallelBFS.bfs(g, START_VERTEX, threads, threshold));
            }
        }

        long seq = measure(graph, g -> SequentialBFS.bfs(g, START_VERTEX));

        for (int i = 0; i < threadsSet.length; i++) {
            int threads = threadsSet[i];

            System.out.printf("%12d %12d", threads, seq);

            for (int j = 0; j < multipliers.length; j++) {
                long par = parTimes[i][j];
                double speedup = (double) seq / par;

                System.out.printf(" | %4d ms (%.2f)", par, speedup);
            }
            System.out.println();
        }
    }

    /*
     * Compares different parallel implementations (ForkJoin, FixedThreadPool,
     * SingleQueue) across different graph sizes
     */
    private static void runPoolCompSizeExperiment() {

        System.out.println("\nPOOL COMPARISON: GRAPH SIZE EXPERIMENT");

        int threads = 128;
        int threshold = 1280;

        int[] graphSizes = { 100_000, 400_000, 600_000, 800_000, 1_000_000, 1_200_000, 1_400_000, 1_600_000,
                1_800_000 };

        System.out.printf("%12s %12s %20s %20s %20s%n",
                "N", "Seq(ms)", "ForkJoin", "FixedPool", "SingleQueue");

        for (int n : graphSizes) {

            int[][] graph = GraphGenerator.generate(n, new Random(RANDOM_SEED));

            validateImplementation(graph, threads, threshold);

            long fj = measure(graph,
                    g -> ParallelBFSVariants.forkJoinBFS(g, START_VERTEX, threads, threshold));
            long fp = measure(graph,
                    g -> ParallelBFSVariants.fixedThreadPoolBFS(g, START_VERTEX, threads));
            long sq = measure(graph,
                    g -> ParallelBFSVariants.singleQueueBFS(g, START_VERTEX, threads));

            long seq = measure(graph, g -> SequentialBFS.bfs(g, START_VERTEX));

            double spFj = (double) seq / fj;
            double spFp = (double) seq / fp;
            double spSq = (double) seq / sq;

            System.out.printf("%12d %12d | %8d ms (%.2f) | %8d ms (%.2f) | %8d ms (%.2f)%n",
                    n, seq, fj, spFj, fp, spFp, sq, spSq);
        }
    }

    /*
     * Compares different parallel implementations (ForkJoin, FixedThreadPool,
     * SingleQueue) across different threads values
     */
    private static void runPoolCompThreadExperiment() {
        System.out.println("\nPOOL COMPARISON: THREAD EXPERIMENT");

        int n = 1_600_000;
        int threshold = 1280;

        int[] threadsSet = { 4, 8, 16, 32, 64, 128, 256, 512 };

        System.out.printf("%12s %12s %20s %20s %20s%n",
                "Threads", "Seq(ms)", "ForkJoin", "FixedPool", "SingleQueue");

        int[][] graph = GraphGenerator.generate(n, new Random(RANDOM_SEED));

        validateImplementation(graph, 128, threshold);

        long[] fjTimes = new long[threadsSet.length];
        long[] fpTimes = new long[threadsSet.length];
        long[] sqTimes = new long[threadsSet.length];

        for (int i = 0; i < threadsSet.length; i++) {
            int threads = threadsSet[i];

            fjTimes[i] = measure(graph,
                    g -> ParallelBFSVariants.forkJoinBFS(g, START_VERTEX, threads, threshold));
            fpTimes[i] = measure(graph,
                    g -> ParallelBFSVariants.fixedThreadPoolBFS(g, START_VERTEX, threads));
            sqTimes[i] = measure(graph,
                    g -> ParallelBFSVariants.singleQueueBFS(g, START_VERTEX, threads));
        }

        long seq = measure(graph, g -> SequentialBFS.bfs(g, START_VERTEX));

        for (int i = 0; i < threadsSet.length; i++) {
            int threads = threadsSet[i];

            double spFj = (double) seq / fjTimes[i];
            double spFp = (double) seq / fpTimes[i];
            double spSq = (double) seq / sqTimes[i];

            System.out.printf("%12d %12d | %8d ms (%.2f) | %8d ms (%.2f) | %8d ms (%.2f)%n",
                    threads, seq, fjTimes[i], spFj, fpTimes[i], spFp, sqTimes[i], spSq);
        }
    }

    /*
     * Measures execution time; runs multiple times to get an accurate average
     */
    private static long measure(int[][] graph, BFSRunner runner) {
        long sum = 0;

        for (int i = 0; i < MEASURE_RUNS; i++) {

            long t1 = System.nanoTime();
            runner.run(graph);
            long t2 = System.nanoTime();

            if (i >= 1) {
                sum += (t2 - t1);
            }
        }

        return sum / (MEASURE_RUNS - 1) / 1_000_000;
    }

    /*
     * Checks whether results of parallel and sequential algorithms are equal
     */
    private static void validateImplementation(int[][] graph, int threads, int threshold) {
        BFSResult par = ParallelBFS.bfs(graph, START_VERTEX, threads, threshold);

        BFSResult seq = SequentialBFS.bfs(graph, START_VERTEX);

        if (!Arrays.equals(par.getDistance(), seq.getDistance())) {
            throw new RuntimeException("Incorrect result of parallel realization");
        }
    }
}
