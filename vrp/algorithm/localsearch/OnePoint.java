package vrp.algorithm.localsearch;

import vrp.model.*;
import java.util.*;

/**
 * Optimized One-Point relocate operator with O(1) delta evaluation.
 * Uses best improvement strategy: evaluates all moves and selects the best one.
 * Supports record-to-record acceptance criterion.
 */
public class OnePoint implements LocalSearchOperator {
    private final DistanceMatrix dist;
    private final double deltaTol;
    private final int maxNoImproveIterations;

    public OnePoint(DistanceMatrix dist, double deltaTol, int maxNoImproveIterations) {
        this.dist = dist;
        this.deltaTol = deltaTol;
        this.maxNoImproveIterations = maxNoImproveIterations;
    }

    private static final int DEPOT_ID = 0;

    @Override
    public Solution apply(Solution solution) {
        List<Vehicle> vehicles = deepCopyVehicles(solution.getVehicles());
        Solution current = new Solution(vehicles);
        double currentCost = current.evaluate(dist);
        double reference = currentCost;

        int noImprove = 0;
        while (noImprove < maxNoImproveIterations) {
            boolean improved = false;
            
            // Best improvement: track the best move
            double bestDelta = 0.0;
            int bestS = -1, bestI = -1, bestT = -1, bestPos = -1;
            
            // Xét từng xe
            for (int s = 0; s < vehicles.size(); s++) {
                Vehicle vs = vehicles.get(s);
                List<Node> rs = vs.getRoute();
                int ns = rs.size();
                if (ns == 0) continue;
                
                // Xét từng nút trên xe nguồn
                for (int i = 0; i < ns; i++) {
                    Node node = rs.get(i);
                    // Xét từng xe đích
                    for (int t = 0; t < vehicles.size(); t++) {
                        Vehicle vt = vehicles.get(t);
                        List<Node> rt = vt.getRoute();
                        int nt = rt.size();
                        // Xét từng vị trí chèn trong xe đích
                        for (int pos = 0; pos <= nt; pos++) {
                            // No-op cases for same route
                            if (s == t && (pos == i || pos == i + 1)) continue;

                            // Capacity check
                            if (vs != vt) {
                                if (vt.getLoad() + node.getDemand() > vt.getCapacity()) continue;
                            }

                            //---------------------
                            // O(1) Delta Evaluation (including depot)
                            //---------------------

                            double delta = 0.0;

                            // ========== Remove from source ==========
                            int prevSId = (i > 0) ? rs.get(i - 1).getId() : DEPOT_ID;
                            int nextSId = (i + 1 < ns) ? rs.get(i + 1).getId() : DEPOT_ID;

                            // Remove edges: prevS -> node -> nextS
                            delta -= dist.getDistance(prevSId, node.getId());
                            delta -= dist.getDistance(node.getId(), nextSId);
                            // Add direct edge: prevS -> nextS
                            delta += dist.getDistance(prevSId, nextSId);

                            // ========== Insert into target ==========
                            int prevTId, nextTId;
                            if (s == t) {
                                // Same route: adjust for removal
                                int insertPos = pos;
                                if (pos > i) insertPos--;
                                
                                // After removal, route has (ns-1) nodes
                                if (insertPos == 0) {
                                    prevTId = DEPOT_ID;
                                } else if (insertPos <= i) {
                                    prevTId = rt.get(insertPos - 1).getId();
                                } else {
                                    prevTId = rt.get(insertPos).getId();
                                }
                                
                                if (insertPos >= nt - 1) {
                                    nextTId = DEPOT_ID;
                                } else if (insertPos < i) {
                                    nextTId = rt.get(insertPos).getId();
                                } else {
                                    nextTId = rt.get(insertPos + 1).getId();
                                }
                            } else {
                                // Different routes
                                prevTId = (pos > 0) ? rt.get(pos - 1).getId() : DEPOT_ID;
                                nextTId = (pos < nt) ? rt.get(pos).getId() : DEPOT_ID;
                            }

                            // Remove direct edge: prevT -> nextT
                            delta -= dist.getDistance(prevTId, nextTId);
                            // Add edges: prevT -> node -> nextT
                            delta += dist.getDistance(prevTId, node.getId());
                            delta += dist.getDistance(node.getId(), nextTId);

                            double candCost = currentCost + delta;

                            // Record-to-record acceptance + track best move
                            if (candCost <= reference + deltaTol) {
                                if (delta < bestDelta) {
                                    bestDelta = delta;
                                    bestS = s;
                                    bestI = i;
                                    bestT = t;
                                    bestPos = pos;
                                }
                            }
                        }
                    }
                }
            }

            // Apply the best move found (if any)
            if (bestS != -1) {
                Vehicle vs = vehicles.get(bestS);
                Vehicle vt = vehicles.get(bestT);
                List<Node> rs = vs.getRoute();
                List<Node> rt = vt.getRoute();
                
                Node node = rs.get(bestI);
                
                // Remove from source
                rs.remove(bestI);
                vs.setLoad(vs.getLoad() - node.getDemand());

                // Insert into target
                int realPos = bestPos;
                if (bestS == bestT && bestPos > bestI) realPos = bestPos - 1;
                rt.add(realPos, node);
                vt.setLoad(vt.getLoad() + node.getDemand());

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
