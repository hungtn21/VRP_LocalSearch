package vrp;

import vrp.algorithm.constructive.ClarkWright;
import vrp.model.*;
import java.util.*;

public class MainClarkWright {
    public static void main(String[] args) {
        Random rnd = new Random(12345);

        int numCustomers = 30; // excluding depot
        Node[] nodes = new Node[numCustomers + 1];
        // Depot at (0,0)
        nodes[0] = new Node(0, 0.0, 0.0, 0.0);

        // Create customers with random coordinates and demand 1 or 2 (~20% chance 2)
        for (int i = 1; i <= numCustomers; i++) {
            double x = rnd.nextDouble() * 100 - 50; // -50..50
            double y = rnd.nextDouble() * 100 - 50;
            int demand = (rnd.nextDouble() < 0.20) ? 2 : 1;
            nodes[i] = new Node(i, x, y, demand);
        }

        DistanceMatrix dist = new DistanceMatrix(nodes);

        // Vehicles: 100 vehicles, capacity 16
        List<Vehicle> vehicles = new ArrayList<>();
        for (int i = 0; i < 100; i++) vehicles.add(new Vehicle(i, 16.0));

        ClarkWright cw = new ClarkWright(nodes, dist);
        List<Vehicle> initial = cw.buildInitialSolution(vehicles);

        System.out.println("Initial solution routes (customer IDs) :");
        int totalDemand = 0;
        for (Vehicle v : initial) {
            System.out.print("Vehicle " + v.getId() + ": ");
            int routeDemand = 0;
            for (Node n : v.getRoute()) {
                System.out.print(n.getId() + " ");
                routeDemand += n.getDemand();
            }
            totalDemand += routeDemand;
            System.out.println(" | load=" + v.getLoad() + " (sumDemandCheck=" + routeDemand + ")");
        }

        System.out.println("Total demand across vehicles (sum of routeDemand checks): " + totalDemand);

        Solution sol = new Solution(initial);
        double total = sol.evaluate(dist);
        System.out.println("Total distance (sum of inter-customer edges): " + total);
    }
}
