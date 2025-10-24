package vrp.model;

import java.util.List;

public class Solution {
    private List<Vehicle> vehicles;
    private double totalDistance;
    private static final int DEPOT_ID = 0; // Depot is always node 0

    public Solution(List<Vehicle> vehicles) {
        this.vehicles = vehicles;
    }

    public double evaluate(DistanceMatrix dist) {
        double total = 0;
        for (Vehicle v : vehicles) {
            List<Node> route = v.getRoute();
            if (route.isEmpty()) continue;
            
            double cost = 0;
            
            // Distance from depot to first customer
            cost += dist.getDistance(DEPOT_ID, route.get(0).getId());
            
            // Distance between consecutive customers
            for (int i = 0; i + 1 < route.size(); i++) {
                cost += dist.getDistance(route.get(i).getId(), route.get(i + 1).getId());
            }
            
            // Distance from last customer back to depot
            cost += dist.getDistance(route.get(route.size() - 1).getId(), DEPOT_ID);
            
            total += cost;
        }
        this.totalDistance = total;
        return total;
    }

    public double getTotalDistance() { return totalDistance; }
    public List<Vehicle> getVehicles() { return vehicles; }
}
