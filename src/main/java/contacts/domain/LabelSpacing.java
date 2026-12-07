package contacts.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Nudges nodes apart until no two names drawn above them overlap. Each overlapping
 * pair moves apart along the axis that needs the smaller move, which keeps the
 * shape of the layout while clearing collisions in a handful of passes.
 */
final class LabelSpacing {

    /** Approximate width of one character of an 18-unit label, plus a gap on each side. */
    private static final double CHAR_WIDTH = 10;
    private static final double GAP = 6;
    /** A name sits above its node: the box runs from the top of the text to below the dot. */
    private static final double ABOVE = 38;
    private static final double BELOW = 12;
    private static final double MARGIN_TOP = 45;
    private static final double MARGIN_BOTTOM = 15;
    private static final int MAX_PASSES = 300;

    private LabelSpacing() {
    }

    static void separate(Map<Long, double[]> points, Map<Long, String> labels, int width, int height) {
        List<Long> ids = new ArrayList<>(points.keySet());
        for (int pass = 0; pass < MAX_PASSES; pass++) {
            boolean moved = false;
            for (int i = 0; i < ids.size(); i++) {
                for (int j = 0; j < i; j++) {
                    moved |= pushApart(points.get(ids.get(i)), halfWidth(labels.get(ids.get(i))),
                            points.get(ids.get(j)), halfWidth(labels.get(ids.get(j))));
                }
            }
            for (Long id : ids) {
                double[] p = points.get(id);
                double half = halfWidth(labels.get(id));
                p[0] = Math.max(half, Math.min(width - half, p[0]));
                p[1] = Math.max(MARGIN_TOP, Math.min(height - MARGIN_BOTTOM, p[1]));
            }
            if (!moved) {
                return;
            }
        }
    }

    private static double halfWidth(String label) {
        return label.length() * CHAR_WIDTH / 2 + GAP;
    }

    private static boolean pushApart(double[] a, double halfA, double[] b, double halfB) {
        double overlapX = Math.min(a[0] + halfA, b[0] + halfB) - Math.max(a[0] - halfA, b[0] - halfB);
        double overlapY = Math.min(a[1] + BELOW, b[1] + BELOW) - Math.max(a[1] - ABOVE, b[1] - ABOVE);
        if (overlapX <= 0 || overlapY <= 0) {
            return false;
        }
        int axis = overlapY < overlapX ? 1 : 0;
        double overlap = axis == 1 ? overlapY : overlapX;
        double sign = a[axis] > b[axis] || (a[axis] == b[axis] && a[1 - axis] >= b[1 - axis]) ? 1 : -1;
        a[axis] += sign * (overlap / 2 + 0.5);
        b[axis] -= sign * (overlap / 2 + 0.5);
        return true;
    }
}
