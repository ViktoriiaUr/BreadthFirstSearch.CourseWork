/*
* Stores the results of the BFS algorithm
 */
public class BFSResult {
    public final int[] distance;
    public final int[] parent;

    public BFSResult(int[] distance, int[] parent) {
        this.distance = distance;
        this.parent = parent;
    }

    /*
     * Returns the array of distances from the source vertex
     */
    public int[] getDistance() {
        return distance;
    }

    /*
     * Returns the array of parent nodes for each vertex
     */
    public int[] getParent() {
        return parent;
    }
}
