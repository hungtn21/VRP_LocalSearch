package vrp;

import vrp.algorithm.constructive.Sweep;
import vrp.model.*;
import vrp.visual.RouteViewer;
import vrp.algorithm.localsearch.*;
import java.util.*;

public class Main {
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
            int demand = (rnd.nextDouble() < 0.40) ? 2 : 1;
            nodes[i] = new Node(i, x, y, demand);
        }

        DistanceMatrix dist = new DistanceMatrix(nodes);

    // Vehicles: 3 vehicles, capacity 16
    List<Vehicle> vehicles = new ArrayList<>();
    for (int i = 0; i < 3; i++) vehicles.add(new Vehicle(i, 16.0));

    Sweep sw = new Sweep(nodes);
    List<Vehicle> initial = sw.buildInitialSolution(vehicles);
    RouteViewer.show(nodes[0], initial);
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
    System.out.println("Before TwoOpt total distance: " + total);

    // Multi-operator loop: TwoOpt, OnePoint in round-robin
    // Reduced budgets and logging to avoid very long runs
    TwoOpt twoOpt = new TwoOpt(dist, 1 /*deltaTol*/, 5 /*maxNoImprove*/);
    OnePoint onePoint = new OnePoint(dist, 1, 5);
    
    List<LocalSearchOperator> ops = Arrays.asList(twoOpt, onePoint);
    Solution current = sol;
    double currentCost = current.evaluate(dist);
    boolean improvedAny = true;
    int rounds = 0;
    while (improvedAny && rounds < 50) { // limit rounds to avoid long runs
        improvedAny = false;
        for (LocalSearchOperator op : ops) {
            String name = op.getClass().getSimpleName();
            System.out.println("Running operator: " + name + " ...");
            long t0 = System.currentTimeMillis();
            Solution cand = op.apply(current);
            long t1 = System.currentTimeMillis();
            double candCost = cand.evaluate(dist);
            System.out.println("Operator " + name + " finished in " + (t1 - t0) + " ms, cost=" + candCost);
            if (candCost + 1e-9 < currentCost) {
                current = cand;
                currentCost = candCost;
                improvedAny = true;
                System.out.println("Operator " + name + " improved to " + candCost);
            }
        }
        rounds++;
    }

    System.out.println("After multi-operator optimization total distance: " + currentCost);
    RouteViewer.show(nodes[0], current.getVehicles());
    }
}
