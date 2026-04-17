public class SequentialBFS {
    private static final int WHITE = 0;
    private static final int GRAY = 1;
    private static final int BLACK = 2;

    /*
     * Standard sequential BFS implementation using frontier arrays. It finds the
     * shortest distance from the start node to all other nodes
     */
    public static BFSResult bfs(int[][] graph, int start) {
        int n = graph.length;

        int[] color = new int[n];
        int[] distance = new int[n];
        int[] parent = new int[n];

        for (int i = 0; i < n; i++) {
            color[i] = WHITE;
            distance[i] = Integer.MAX_VALUE;
            parent[i] = -1;
        }

        color[start] = GRAY;
        distance[start] = 0;
        parent[start] = -1;

        int[] currentFrontier = new int[n];
        int[] nextFrontier = new int[n];

        int currentSize = 0;
        int nextSize = 0;

        currentFrontier[currentSize++] = start;

        while (currentSize > 0) {
            nextSize = 0;

            for (int i = 0; i < currentSize; i++) {
                int u = currentFrontier[i];

                for (int v : graph[u]) {
                    if (color[v] == WHITE) {
                        color[v] = GRAY;
                        distance[v] = distance[u] + 1;
                        parent[v] = u;

                        nextFrontier[nextSize++] = v;
                    }
                }

                color[u] = BLACK;
            }

            int[] temp = currentFrontier;
            currentFrontier = nextFrontier;
            nextFrontier = temp;

            currentSize = nextSize;
        }

        return new BFSResult(distance, parent);
    }
}