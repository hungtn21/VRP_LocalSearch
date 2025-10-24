package vrp.visual;

import vrp.model.*;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.RenderingHints;
import javax.swing.*;
import java.util.*;

public class RouteViewer extends JPanel {
    private Node depot;
    private List<Vehicle> vehicles;
    private int margin = 40;
    private int pointSize = 6;

    public RouteViewer(Node depot, List<Vehicle> vehicles) {
        this.depot = depot;
        this.vehicles = vehicles;
        setPreferredSize(new Dimension(800, 800));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // find bounds
        double minX = depot.getX(), maxX = depot.getX();
        double minY = depot.getY(), maxY = depot.getY();
        for (Vehicle v : vehicles) {
            for (Node n : v.getRoute()) {
                minX = Math.min(minX, n.getX()); maxX = Math.max(maxX, n.getX());
                minY = Math.min(minY, n.getY()); maxY = Math.max(maxY, n.getY());
            }
        }

        double width = Math.max(1e-6, maxX - minX);
        double height = Math.max(1e-6, maxY - minY);

        int w = getWidth() - margin * 2;
        int h = getHeight() - margin * 2;

        // draw axes background
        g2.setColor(Color.white);
        g2.fillRect(0, 0, getWidth(), getHeight());

        Random rnd = new Random(42);
        Color[] palette = new Color[vehicles.size()];
        for (int i = 0; i < palette.length; i++) palette[i] = Color.getHSBColor(rnd.nextFloat(), 0.6f, 0.9f);

        // draw routes
        for (int vi = 0; vi < vehicles.size(); vi++) {
            Vehicle v = vehicles.get(vi);
            List<Node> r = v.getRoute();
            if (r.isEmpty()) continue;
            g2.setColor(palette[vi % palette.length]);
            // draw lines depot -> first -> ... -> last -> depot
            int px = transformX(depot.getX(), minX, width, w);
            int py = transformY(depot.getY(), minY, height, h);
            for (Node n : r) {
                int nx = transformX(n.getX(), minX, width, w);
                int ny = transformY(n.getY(), minY, height, h);
                g2.setStroke(new BasicStroke(2));
                g2.drawLine(px, py, nx, ny);
                px = nx; py = ny;
            }
            // return to depot
            int dx = transformX(depot.getX(), minX, width, w);
            int dy = transformY(depot.getY(), minY, height, h);
            g2.drawLine(px, py, dx, dy);
        }

        // draw nodes: depot as black square, customers as circles
        g2.setColor(Color.black);
        int dx = transformX(depot.getX(), minX, width, w);
        int dy = transformY(depot.getY(), minY, height, h);
        g2.fillRect(dx - pointSize, dy - pointSize, pointSize*2, pointSize*2);

        for (int vi = 0; vi < vehicles.size(); vi++) {
            Vehicle v = vehicles.get(vi);
            List<Node> r = v.getRoute();
            Color c = Color.getHSBColor((float)vi/Math.max(1,vehicles.size()), 0.6f, 0.9f);
            g2.setColor(c);
            for (Node n : r) {
                int nx = transformX(n.getX(), minX, width, w);
                int ny = transformY(n.getY(), minY, height, h);
                g2.fillOval(nx - pointSize, ny - pointSize, pointSize*2, pointSize*2);
            }
        }
    }

    private int transformX(double x, double minX, double width, int w) {
        double frac = (x - minX) / width;
        return margin + (int)(frac * w);
    }
    private int transformY(double y, double minY, double height, int h) {
        double frac = (y - minY) / height;
        // invert y for screen coords
        return margin + (int)((1 - frac) * h);
    }

    public static void show(Node depot, List<Vehicle> vehicles) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Route Viewer");
            f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            RouteViewer panel = new RouteViewer(depot, vehicles);
            f.getContentPane().add(new JScrollPane(panel));
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
