import java.util.Random;

public class GraphGenerator {
    /*
     * Generates a random graph with n vertices.
     * Each vertex will have exactly 500 neighbors
     */
    public static int[][] generate(int n, Random random) {
        int degree = 500;

        int[][] graph = new int[n][];
        for (int i = 0; i < n; i++) {
            graph[i] = new int[degree];
            for (int j = 0; j < degree; j++) {
                graph[i][j] = random.nextInt(n);
            }
        }
        return graph;
    }
}