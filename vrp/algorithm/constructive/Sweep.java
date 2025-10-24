package vrp.algorithm.constructive;

import vrp.model.*;
import java.util.*;

public class Sweep {
    private Node depot;
    private Node[] nodes;

    public Sweep(Node[] nodes) {
        this.nodes = nodes;
        this.depot = nodes[0];
    }

    public List<Vehicle> buildInitialSolution(List<Vehicle> vehicles) {
        // Reset vehicles
        for (Vehicle v : vehicles) {
            v.getRoute().clear();
            v.setLoad(0);
        }

        // Build list of customers with angle
        class Cust {
            Node n;
            double angle;
            Cust(Node n, double angle) { this.n = n; this.angle = angle; }
        }

        List<Cust> list = new ArrayList<>();
        for (int i = 1; i < nodes.length; i++) {
            Node c = nodes[i];
            double dx = c.getX() - depot.getX();
            double dy = c.getY() - depot.getY();
            double angle = Math.atan2(dy, dx); // -pi..pi
            list.add(new Cust(c, angle));
        }

        list.sort(Comparator.comparingDouble(a -> a.angle));

        int vehicleIndex = 0;
        Map<Node, Vehicle> nodeToVehicle = new HashMap<>();

        for (Cust c : list) {
            boolean assigned = false;
            // try to place in current vehicle, otherwise move to next
            int attempts = 0;
            while (!assigned && attempts < vehicles.size()) {
                Vehicle v = vehicles.get(vehicleIndex);
                double newLoad = v.getLoad() + c.n.getDemand();
                if (newLoad <= v.getCapacity()) {
                    v.addNode(c.n);
                    nodeToVehicle.put(c.n, v);
                    assigned = true;
                } else {
                    vehicleIndex = (vehicleIndex + 1) % vehicles.size();
                    attempts++;
                }
            }
            if (!assigned) {
                // no existing vehicle can take this customer; try to create a new vehicle
                Vehicle extra = new Vehicle(vehicles.size(), Math.max(c.n.getDemand(), 0));
                extra.addNode(c.n);
                vehicles.add(extra);
                nodeToVehicle.put(c.n, extra);
                vehicleIndex = vehicles.size() - 1;
            }
        }

        return vehicles;
    }
}
