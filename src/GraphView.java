import java.awt.*;
import java.awt.geom.*;
import java.util.List;
import javax.swing.JPanel;

/** Vizaton grafin e shembullit sipas renditjes së kulmeve në punim. */
@SuppressWarnings("serial")
final class GraphView extends JPanel {
    private final GraphTraversal.Graph graph;
    private int start, target, active = -1, from = -1;
    private List<Integer> visited = List.of(), path = List.of();

    // Koordinatat relative të figurës 1. Brinjët merren nga listat e fqinjësisë.
    private static final double[][] POSITIONS = {
        {0, .5}, {.27, 0}, {.27, 1}, {.61, 0}, {.55, .5}, {.83, 1}, {1, 0}
    };

    GraphView(GraphTraversal.Graph graph) {
        this.graph = graph;
        setOpaque(false);
        getAccessibleContext().setAccessibleName("Grafi i paorientuar i shembullit");
    }

    void showStep(int start, int target, int active, int from, List<Integer> visited, List<Integer> path) {
        this.start = start;
        this.target = target;
        this.active = active;
        this.from = from;
        this.visited = visited;
        this.path = path;
        repaint();
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D p = Style.smooth(graphics);
        int w = getWidth(), h = getHeight();
        p.setColor(new Color(0xFBFCFF));
        p.fillRect(0, 0, w, h);
        p.setColor(new Color(0xDFE5F0));
        for (int x = w / 2 % 22; x < w; x += 22)
            for (int y = h / 2 % 22; y < h; y += 22)
                p.fill(new Ellipse2D.Double(x, y, 1.8, 1.8));

        int r = Math.max(18, Math.min(32, Math.min(w / 24, h / 14)));
        double width = Math.min(w - 142, h * 1.7);
        double height = Math.min(h - 2 * (r + 39), width * .62);
        Point[] points = new Point[POSITIONS.length];
        for (int i = 0; i < points.length; i++) {
            int x = (int) Math.round(w / 2.0 + (POSITIONS[i][0] - .5) * width);
            int y = (int) Math.round(h / 2.0 + (POSITIONS[i][1] - .5) * height);
            points[i] = new Point(x, y);
        }

        p.setStroke(new BasicStroke(2.6f));
        p.setColor(new Color(0xB8C5D9));
        for (int u = 0; u < graph.adj.size(); u++) {
            for (int v : graph.adj.get(u)) {
                if (u < v) p.draw(new Line2D.Double(points[u], points[v]));
            }
        }
        for (int i = 1; i < path.size(); i++)
            drawArrow(p, points[path.get(i - 1)], points[path.get(i)], Style.PURPLE);
        if (active >= 0 && from >= 0) drawArrow(p, points[from], points[active], Style.GOLD);
        for (int v = 0; v < points.length; v++) drawVertex(p, points[v], r, v);
        p.dispose();
    }

    private void drawArrow(Graphics2D p, Point from, Point to, Color color) {
        p.setColor(color);
        p.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        p.draw(new Line2D.Double(from, to));
        AffineTransform original = p.getTransform();
        p.translate((from.x + to.x) / 2.0, (from.y + to.y) / 2.0);
        p.rotate(Math.atan2(to.y - from.y, to.x - from.x));
        p.drawPolyline(new int[]{-4, 4, -4}, new int[]{-7, 0, 7}, 3);
        p.setTransform(original);
    }

    private void drawVertex(Graphics2D p, Point point, int r, int v) {
        int x = point.x, y = point.y;
        boolean current = v == active, onPath = path.contains(v), seen = visited.contains(v);
        Color outline = current ? Style.GOLD : onPath ? Style.PURPLE :
                seen ? Style.GREEN : new Color(0x9DAEC6);
        Color fill = current ? Style.CREAM : onPath ? Style.PURPLE :
                seen ? Style.MINT : Color.WHITE;

        if (current || onPath) {
            p.setColor(current ? new Color(251, 183, 39, 64) : new Color(86, 70, 219, 34));
            p.fillOval(x - r - 6, y - r - 6, 2 * r + 12, 2 * r + 12);
        }
        p.setColor(fill);
        p.fillOval(x - r, y - r, 2 * r, 2 * r);
        p.setStroke(new BasicStroke(current ? 3 : 2.3f));
        p.setColor(outline);
        p.drawOval(x - r, y - r, 2 * r, 2 * r);
        p.setColor(current ? Style.GOLD : onPath ? Color.WHITE : seen ? Style.GREEN : Style.MUTED);
        p.setFont(Style.font(Math.max(16, r * 3 / 4), true));
        centered(p, String.valueOf(v), x, y);

        if (v == start || v == target || graph.adj.get(v).isEmpty()) {
            String text = v == start && v == target ? "Nisja dhe caku" :
                    v == start ? "Nisja" : v == target ? "Caku" : "I izoluar";
            int labelY = y + (POSITIONS[v][1] == 0 || v == 0 ? -1 : 1) * (r + 21);
            p.setFont(Style.font(13, true));
            int width = p.getFontMetrics().stringWidth(text) + 14;
            if (v == 4) x -= width / 4;
            p.setColor(new Color(0xFBFCFF));
            p.fillRoundRect(x - width / 2, labelY - 11, width, 22, 12, 12);
            p.setColor(v == start || v == target ? Style.PURPLE : Style.MUTED);
            centered(p, text, x, labelY);
        }
    }

    private void centered(Graphics2D p, String text, int x, int y) {
        FontMetrics fm = p.getFontMetrics();
        p.drawString(text, x - fm.stringWidth(text) / 2, y + (fm.getAscent() - fm.getDescent()) / 2);
    }
}
