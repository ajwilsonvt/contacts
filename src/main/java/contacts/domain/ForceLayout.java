package contacts.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * A deterministic graph layout. Each connected group is placed with a small
 * Fruchterman-Reingold simulation in its own cell of a grid, largest group
 * first, so separate groups never push one another into the corners. Every
 * group starts on a circle in id order and runs a fixed number of steps with
 * no randomness, so the same data always draws the same picture.
 */
public final class ForceLayout {

    public static final int WIDTH = 1000;
    public static final int HEIGHT = 700;
    private static final int STEPS = 200;
    /** Room around a cell's nodes: wide enough for a centered name, tall enough for one above. */
    private static final double PAD_X = 80;
    private static final double PAD_TOP = 45;
    private static final double PAD_BOTTOM = 20;
    /** Keeps a two- or three-node group compact instead of stretched across a whole cell. */
    private static final double MAX_EDGE = 170;

    public record Point(long id, int x, int y) {
    }

    private ForceLayout() {
    }

    /** Lays out the given contacts; labels are their display names, used to keep names apart. */
    public static List<Point> layout(Map<Long, String> labels, List<Link> links) {
        List<List<Long>> groups = groups(labels.keySet(), links);
        int columns = (int) Math.ceil(Math.sqrt(groups.size() * (double) WIDTH / HEIGHT));
        int rows = (int) Math.ceil(groups.size() / (double) columns);
        double cellWidth = (double) WIDTH / Math.max(1, columns);
        double cellHeight = (double) HEIGHT / Math.max(1, rows);
        Map<Long, double[]> placed = new TreeMap<>();
        for (int g = 0; g < groups.size(); g++) {
            // A short last row is centered rather than left-aligned.
            int inRow = Math.min(columns, groups.size() - (g / columns) * columns);
            double left = (g % columns + (columns - inRow) / 2.0) * cellWidth;
            double top = (g / columns) * cellHeight;
            Map<Long, double[]> local = simulate(groups.get(g), links);
            fit(local, left + PAD_X, top + PAD_TOP, cellWidth - 2 * PAD_X, cellHeight - PAD_TOP - PAD_BOTTOM);
            placed.putAll(local);
        }
        LabelSpacing.separate(placed, labels, WIDTH, HEIGHT);
        List<Point> points = new ArrayList<>(placed.size());
        placed.forEach((id, p) -> points.add(new Point(id, (int) Math.round(p[0]), (int) Math.round(p[1]))));
        return points;
    }

    /** Connected groups, largest first, ties broken by smallest id. */
    private static List<List<Long>> groups(Iterable<Long> ids, List<Link> links) {
        Map<Long, Long> parent = new TreeMap<>();
        ids.forEach(id -> parent.put(id, id));
        for (Link link : links) {
            if (parent.containsKey(link.firstId()) && parent.containsKey(link.secondId())) {
                parent.put(root(parent, link.firstId()), root(parent, link.secondId()));
            }
        }
        Map<Long, List<Long>> byRoot = new TreeMap<>();
        parent.keySet().forEach(id -> byRoot.computeIfAbsent(root(parent, id), r -> new ArrayList<>()).add(id));
        return byRoot.values().stream()
                .sorted(Comparator.<List<Long>>comparingInt(List::size).reversed()
                        .thenComparingLong(group -> group.get(0)))
                .toList();
    }

    private static long root(Map<Long, Long> parent, long id) {
        long current = id;
        while (parent.get(current) != current) {
            current = parent.get(current);
        }
        return current;
    }

    /** Runs the simulation in unit space; several links between one pair pull only once. */
    private static Map<Long, double[]> simulate(List<Long> group, List<Link> links) {
        int n = group.size();
        Map<Long, Integer> index = new HashMap<>();
        double[] x = new double[n];
        double[] y = new double[n];
        for (int i = 0; i < n; i++) {
            index.put(group.get(i), i);
            x[i] = Math.cos(2 * Math.PI * i / n);
            y[i] = Math.sin(2 * Math.PI * i / n);
        }
        boolean[][] linked = new boolean[n][n];
        for (Link link : links) {
            Integer a = index.get(link.firstId());
            Integer b = index.get(link.secondId());
            if (a != null && b != null) {
                linked[a][b] = true;
                linked[b][a] = true;
            }
        }
        for (int step = 0; step < STEPS; step++) {
            double[] dx = new double[n];
            double[] dy = new double[n];
            for (int i = 0; i < n; i++) {
                // A pull to the group's center keeps the group round and compact.
                dx[i] = -x[i] * 0.1;
                dy[i] = -y[i] * 0.1;
                for (int j = 0; j < n; j++) {
                    if (i != j) {
                        double ex = x[i] - x[j];
                        double ey = y[i] - y[j];
                        double squared = Math.max(1e-4, ex * ex + ey * ey);
                        // Repulsion between every pair, plus attraction when linked.
                        double pull = linked[i][j] ? Math.sqrt(squared) : 0;
                        dx[i] += ex / squared - ex * pull;
                        dy[i] += ey / squared - ey * pull;
                    }
                }
            }
            double limit = 0.2 * (1 - (double) step / STEPS) + 0.005;
            for (int i = 0; i < n; i++) {
                double length = Math.max(1e-9, Math.hypot(dx[i], dy[i]));
                x[i] += dx[i] / length * Math.min(length, limit);
                y[i] += dy[i] / length * Math.min(length, limit);
            }
        }
        Map<Long, double[]> result = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            result.put(group.get(i), new double[] {x[i], y[i]});
        }
        return result;
    }

    /** Scales a group uniformly into a box and centers it there. */
    private static void fit(Map<Long, double[]> points, double left, double top, double width, double height) {
        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        for (double[] p : points.values()) {
            minX = Math.min(minX, p[0]);
            maxX = Math.max(maxX, p[0]);
            minY = Math.min(minY, p[1]);
            maxY = Math.max(maxY, p[1]);
        }
        double spanX = maxX - minX;
        double spanY = maxY - minY;
        double scale = Math.min(MAX_EDGE * Math.max(1, Math.sqrt(points.size())) / Math.max(1e-9, Math.max(spanX, spanY)),
                Math.min(width / Math.max(1e-9, spanX), height / Math.max(1e-9, spanY)));
        double offsetX = left + (width - spanX * scale) / 2;
        double offsetY = top + (height - spanY * scale) / 2;
        for (double[] p : points.values()) {
            p[0] = offsetX + (p[0] - minX) * scale;
            p[1] = offsetY + (p[1] - minY) * scale;
        }
    }
}
