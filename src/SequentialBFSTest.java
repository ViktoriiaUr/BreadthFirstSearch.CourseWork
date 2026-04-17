import java.util.Arrays;

public class SequentialBFSTest {

    public static void main(String[] args) {
        runTests();
    }

    /*
     * Runs manual verification tests on small predefined graphs
     */
    public static void runTests() {
        runTest("GRAPH 1", 5, new int[][] {
                { 0, 1 }, { 0, 2 }, { 1, 3 }, { 1, 4 }
        });

        runTest("GRAPH 2", 8, new int[][] {
                { 0, 1 }, { 0, 2 },
                { 1, 2 }, { 1, 3 },
                { 2, 3 }, { 2, 5 },
                { 3, 4 }, { 3, 6 },
                { 7, 6 }
        });

        runTest("GRAPH 3", 48, new int[][] {
                { 0, 1 }, { 0, 9 }, { 1, 2 }, { 2, 3 }, { 2, 10 }, { 3, 11 },
                { 4, 5 }, { 5, 6 }, { 5, 12 }, { 5, 13 }, { 6, 7 }, { 7, 15 },
                { 8, 16 }, { 8, 17 }, { 9, 8 }, { 10, 18 }, { 11, 4 },
                { 14, 22 }, { 15, 14 }, { 16, 25 }, { 18, 19 }, { 18, 25 },
                { 20, 21 }, { 22, 23 }, { 23, 31 }, { 24, 33 }, { 25, 26 },
                { 25, 32 }, { 26, 35 }, { 27, 20 }, { 28, 36 }, { 30, 38 },
                { 31, 30 }, { 32, 24 }, { 33, 40 }, { 33, 41 }, { 33, 42 },
                { 34, 43 }, { 35, 27 }, { 35, 28 }, { 35, 34 },
                { 36, 29 }, { 36, 37 }, { 38, 39 }, { 39, 47 },
                { 41, 34 }, { 43, 44 }, { 44, 45 }, { 47, 46 }
        });
    }

    /*
     * Executes BFS on graph and prints distance and parent arrays in console
     */
    private static void runTest(String name, int n, int[][] edges) {
        System.out.println("\n" + name);

        int[][] graph = buildGraph(n, edges);
        int start = 0;
        BFSResult res = SequentialBFS.bfs(graph, start);

        System.out.println("Distance:");
        System.out.println(Arrays.toString(res.getDistance()));

        System.out.println("Parent:");
        System.out.println(Arrays.toString(res.getParent()));
    }

    /*
     * Converts a list of edges into an adjacency list int[][]
     */
    private static int[][] buildGraph(int n, int[][] edges) {
        int[] degree = new int[n];

        for (int[] e : edges) {
            degree[e[0]]++;
            degree[e[1]]++;
        }

        int[][] graph = new int[n][];
        for (int i = 0; i < n; i++) {
            graph[i] = new int[degree[i]];
        }

        int[] index = new int[n];

        for (int[] e : edges) {
            int u = e[0];
            int v = e[1];

            graph[u][index[u]++] = v;
            graph[v][index[v]++] = u;
        }

        return graph;
    }
}