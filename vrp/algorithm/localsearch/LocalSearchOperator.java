package vrp.algorithm.localsearch;

import vrp.model.Solution;
import vrp.model.*;
import java.util.*;

public interface LocalSearchOperator {
    Solution apply(Solution solution);
    // Deep copy vehicles
    default List<Vehicle> deepCopyVehicles(List<Vehicle> vehicles) {
        List<Vehicle> copy = new ArrayList<>();
        for (Vehicle v : vehicles) {
            Vehicle nv = new Vehicle(v.getId(), v.getCapacity());
            for (Node n : v.getRoute()) nv.addNode(n);
            nv.setLoad(v.getLoad());
            copy.add(nv);
        }
        return copy;
    }
}
