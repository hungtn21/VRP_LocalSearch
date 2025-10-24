package vrp.algorithm.constructive;

import vrp.model.*;
import java.util.*;

public class ClarkWright {
    private Node depot;
    private Node[] nodes;
    private DistanceMatrix dist;

    public ClarkWright(Node[] nodes, DistanceMatrix dist) {
        this.nodes = nodes;
        this.depot = nodes[0];
        this.dist = dist;
    }

    public List<Vehicle> buildInitialSolution(List<Vehicle> vehicles) {
        // Khởi tạo: mỗi khách 1 route riêng
        Map<Node, Vehicle> nodeToVehicle = new HashMap<>();

        // Reset tất cả các xe trước khi phân bổ khách
        for (Vehicle v : vehicles) {
            v.getRoute().clear();
            v.setLoad(0);
        }

        int vehicleIndex = 0;
        for (int i = 1; i < nodes.length; i++) {
            Vehicle v = vehicles.get(vehicleIndex++);
            v.addNode(nodes[i]);
            nodeToVehicle.put(nodes[i], v);
            if (vehicleIndex == vehicles.size()) vehicleIndex = 0; // vòng lại nếu số xe ít hơn số khách
        }

        // (no debug prints)

        // Tính Savings
        List<Saving> savings = computeSavings();
        savings.sort((a, b) -> Double.compare(b.value, a.value)); // sort giảm dần

        // Thử hợp nhất các route dựa theo giá trị tiết kiệm
        for (Saving s : savings) {
            Vehicle v1 = nodeToVehicle.get(s.i);
            Vehicle v2 = nodeToVehicle.get(s.j);

            // consider this saving

            // nếu 2 node đang ở cùng 1 route thì bỏ qua
            if (v1 == v2) continue;

            // kiểm tra i ở cuối route v1 và j ở đầu route v2
            Node endOfV1 = v1.getLastNode();
            Node startOfV2 = v2.getFirstNode();

            if (endOfV1.equals(s.i) && startOfV2.equals(s.j)) {
                double combinedLoad = v1.getLoad() + v2.getLoad();

                // nếu đủ tải trọng thì gộp route
                if (combinedLoad <= v1.getCapacity()) {
                    // hợp nhất
                    v1.getRoute().addAll(v2.getRoute());
                    v1.setLoad(combinedLoad);

                    // cập nhật lại map node -> vehicle
                    for (Node n : v2.getRoute()) {
                        nodeToVehicle.put(n, v1);
                    }

                    // xóa v2 khỏi danh sách xe đang dùng
                    vehicles.remove(v2);
                }
            }
        }

        return vehicles;
    }

    // Tính toán Savings
    private List<Saving> computeSavings() {
        List<Saving> list = new ArrayList<>();
        for (int i = 1; i < nodes.length; i++) {
            for (int j = i + 1; j < nodes.length; j++) {
                double s = dist.getDistance(depot.getId(), nodes[i].getId())
                         + dist.getDistance(depot.getId(), nodes[j].getId())
                         - dist.getDistance(nodes[i].getId(), nodes[j].getId());
                list.add(new Saving(nodes[i], nodes[j], s));
            }
        }
        return list;
    }

    // Lớp lưu giá trị tiết kiệm
    private static class Saving {
        Node i, j;
        double value;
        Saving(Node i, Node j, double value) {
            this.i = i;
            this.j = j;
            this.value = value;
        }
    }
}
