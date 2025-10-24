package vrp.model;

import java.util.ArrayList;
import java.util.List;

public class Vehicle {
    private int id;
    private double capacity;
    private List<Node> route;
    private double load;

    public Vehicle(int id, double capacity) {
        this.id = id;
        this.capacity = capacity;
        this.route = new ArrayList<>();
        this.load = 0;
    }

    public void addNode(Node node) {
        route.add(node);
        load += node.getDemand();
    }
    public Node getFirstNode() { return route.isEmpty() ? null : route.get(0); }
    public Node getLastNode() { return route.isEmpty() ? null : route.get(route.size() - 1); }
    public List<Node> getRoute() { return route; }
    public double getCapacity() { return capacity; }
    public double getLoad() { return load; }
    public int getId() { return id; }
    public void setLoad(double load) { this.load = load; }
}
