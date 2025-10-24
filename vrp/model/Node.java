package vrp.model;

public class Node {
    private int id;
    private double x;
    private double y;
    private double demand;

    public Node(int id, double x, double y, double demand) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.demand = demand;
    }

    public int getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getDemand() { return demand; }
}
