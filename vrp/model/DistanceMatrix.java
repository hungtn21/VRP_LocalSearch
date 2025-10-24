package vrp.model;

public class DistanceMatrix {
    private double[][] matrix;

    public DistanceMatrix(Node[] nodes) {
        int n = nodes.length;
        matrix = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                matrix[i][j] = Math.hypot(
                    nodes[i].getX() - nodes[j].getX(),
                    nodes[i].getY() - nodes[j].getY()
                );
            }
        }
    }

    public double getDistance(int i, int j) {
        return matrix[i][j];
    }
}
