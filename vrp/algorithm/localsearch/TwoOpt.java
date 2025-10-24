package vrp.algorithm.localsearch;

import vrp.model.*;
import java.util.*;

/**
 * In-place Two-Opt local search (intra-route) with Record-to-Record acceptance.
 * This implementation avoids deep-copying the whole solution for each candidate
 * and computes the 2-opt delta using the distance matrix. It performs
 * best-improvement (evaluates all moves and selects the best one).
 */
public class TwoOpt implements LocalSearchOperator {
    private final DistanceMatrix dist;
    private final double deltaTol; // allowed deviation for record-to-record
    private final int maxNoImproveIterations;
    private static final int DEPOT_ID = 0;

    public TwoOpt(DistanceMatrix dist, double deltaTol, int maxNoImproveIterations) {
        this.dist = dist;
        this.deltaTol = deltaTol;
        this.maxNoImproveIterations = maxNoImproveIterations;
    }

    @Override
    public Solution apply(Solution solution) {
        // operate in-place on a copied vehicle list to avoid mutating caller structures
        List<Vehicle> vehicles = deepCopyVehicles(solution.getVehicles());
        Solution current = new Solution(vehicles);
        double currentCost = current.evaluate(dist);
        double reference = currentCost;

        int noImprove = 0;
        while (noImprove < maxNoImproveIterations) {
            boolean improved = false;
            
            // Best improvement: track the best move
            double bestDelta = 0.0;
            Vehicle bestVehicle = null;
            int bestI = -1, bestK = -1;
            
            for (Vehicle v : vehicles) {
                List<Node> route = v.getRoute();
                int n = route.size();
                if (n < 3) continue;

                for (int i = 0; i < n - 1; i++) {
                    for (int k = i + 1; k < n; k++) {
                        // compute delta for reversing segment i..k
                        // Remove 2 edges and add 2 new edges (including depot)
                        
                        Node B = route.get(i);      // First node of segment
                        Node C = route.get(k);      // Last node of segment
                        
                        // Node before segment (or depot)
                        int prevId = (i > 0) ? route.get(i - 1).getId() : DEPOT_ID;
                        // Node after segment (or depot)
                        int nextId = (k < n - 1) ? route.get(k + 1).getId() : DEPOT_ID;
                        
                        // Remove old edges: prev → B and C → next
                        double removed = dist.getDistance(prevId, B.getId())
                                       + dist.getDistance(C.getId(), nextId);
                        
                        // Add new edges: prev → C and B → next
                        double added = dist.getDistance(prevId, C.getId())
                                     + dist.getDistance(B.getId(), nextId);

                        double delta = added - removed;
                        double candCost = currentCost + delta;

                        // Record-to-record acceptance + track best move
                        if (candCost <= reference + deltaTol) {
                            if (delta < bestDelta) {
                                bestDelta = delta;
                                bestVehicle = v;
                                bestI = i;
                                bestK = k;
                            }
                        }
                    }
                }
            }

            // Apply the best move found (if any)
            if (bestVehicle != null) {
                List<Node> route = bestVehicle.getRoute();
                Collections.reverse(route.subList(bestI, bestK + 1));
                
                currentCost += bestDelta;
                
                if (currentCost < reference) {
                    reference = currentCost;
                    improved = true;
                }
            }

            if (improved) noImprove = 0; 
            else noImprove++;
        }

        return new Solution(vehicles);
    }
}

