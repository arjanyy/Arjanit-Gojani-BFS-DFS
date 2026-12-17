import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicSliderUI;

import static java.awt.BorderLayout.*;
import static javax.swing.BorderFactory.*;

/** Dritarja kryesore dhe komandat e përshkimit. */
final class TraversalUI {
    private final GraphTraversal.Graph graph = GraphTraversal.example();
    private final List<GraphTraversal.Step> steps = new ArrayList<>();
    private GraphTraversal.Result result;
    private int page, index;
    private boolean breadth = true;
    private final GraphView canvas = new GraphView(graph);
    private final JPanel body = Style.panel(new BorderLayout(0, 17));
    private final JPanel simulation = Style.panel(new BorderLayout(20, 0));
    private final JPanel details = Style.panel(new BorderLayout());
    private final JPanel selectors = Style.panel(new BorderLayout());
    private final JButton[] tabs = new JButton[3];
    private final JButton bfs = Style.button("BFS  ·  Në gjerësi", Style.Symbol.BFS,
            Style.Kind.MODE, () -> selectAlgorithm(true));
    private final JButton dfs = Style.button("DFS  ·  Në thellësi", Style.Symbol.DFS,
            Style.Kind.MODE, () -> selectAlgorithm(false));
    private final JComboBox<String> source = vertices("Kulmi i nisjes");
    private final JComboBox<String> target = vertices("Kulmi i cakut");
    private final JComboBox<String> speed = Style.choice("Shpejtësia e animacionit", "0,5×", "1×", "2×");
    private final JButton reset = tool(Style.Symbol.RESET, "Kthehu në fillim", () -> seek(0));
    private final JButton previous = tool(Style.Symbol.BACK, "Hapi i kaluar", () -> seek(index - 1));
    private final JButton next = tool(Style.Symbol.NEXT, "Hapi tjetër", () -> seek(index + 1));
    private final JButton play = Style.button("Luaj", Style.Symbol.PLAY, Style.Kind.PRIMARY, this::toggle);
    private final JSlider timeline = new JSlider();
    private final JLabel progress = Style.label("", 13, true, Style.MUTED);
    private final Timer timer = new Timer(1500, event -> advance());
    private final JPanel modes = Style.card(new GridLayout(1, 2, 4, 0), Color.WHITE, 22);
    private final ExperimentsPanel experiments = new ExperimentsPanel();

    static void open() {
        JFrame frame = new JFrame("Përshkimi i grafeve  •  BFS dhe DFS");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setIconImage(logo());
        frame.setContentPane(new TraversalUI().root());
        Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setSize(Math.min(1220, bounds.width), Math.min(810, bounds.height));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    JPanel root() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Style.PAGE);
        main.setPreferredSize(new Dimension(994, 628));
        main.add(header(), NORTH);
        main.add(body, CENTER);
        body.setBorder(new EmptyBorder(19, 26, 24, 26));

        target.setSelectedIndex(5);
        source.addActionListener(e -> updateGraph());
        target.addActionListener(e -> updateGraph());
        modes.setBorder(new EmptyBorder(4, 4, 5, 4));
        modes.add(bfs);
        modes.add(dfs);
        selectors.add(Style.row(12, Style.label("Nisja", 14, true, Style.MUTED), source,
                Box.createHorizontalStrut(2), Style.label("Caku", 14, true, Style.MUTED), target), EAST);
        selectors.setBorder(new EmptyBorder(4, 0, 0, 0));

        simulation.add(graphPanel(), CENTER);
        simulation.add(details, EAST);
        details.setPreferredSize(new Dimension(370, 0));
        simulation.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent event) {
                int width = Math.min(500, Math.max(370, simulation.getWidth() * 36 / 100));
                details.setPreferredSize(new Dimension(width, 0));
                simulation.revalidate();
            }
        });
        selectAlgorithm(true);
        navigate(0);

        // Në ekrane të vogla të gjitha komandat mbeten të arritshme me lëvizje.
        JScrollPane scroll = new JScrollPane(main);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.getHorizontalScrollBar().setUnitIncrement(24);
        JPanel root = new JPanel(new BorderLayout());
        root.add(scroll);
        return root;
    }

    private static Image logo() {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D p = image.createGraphics();
        JLabel icon = Style.label("", 14, true, Color.WHITE);
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        p.setColor(Style.PURPLE);
        p.fillRoundRect(0, 0, 64, 64, 19, 19);
        new Style.Glyph(Style.Symbol.GRAPH, 44).paintIcon(icon, p, 10, 10);
        p.dispose();
        return image;
    }

    private JPanel header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(createCompoundBorder(createMatteBorder(0, 0, 1, 0, Style.LINE),
                createEmptyBorder(0, 28, 0, 26)));
        header.setPreferredSize(new Dimension(0, 72));
        JLabel title = Style.label("Përshkimi i grafeve", 21, true, Style.INK);
        title.setIcon(new ImageIcon(logo().getScaledInstance(40, 40, Image.SCALE_SMOOTH)));
        title.setIconTextGap(13);
        header.add(title, WEST);
        JPanel navigation = Style.panel(new GridLayout(1, 3, 4, 0));
        String[] names = {"Vizualizimi", "Krahasimi", "Eksperimentet"};
        Style.Symbol[] icons = {Style.Symbol.GRAPH, Style.Symbol.COMPARE, Style.Symbol.CHART};
        for (int i = 0; i < tabs.length; i++) {
            int tab = i;
            tabs[i] = Style.button(names[i], icons[i], Style.Kind.TAB, () -> navigate(tab));
            navigation.add(tabs[i]);
        }
        header.add(navigation, EAST);
        return header;
    }

    private void navigate(int tab) {
        timer.stop();
        page = tab;
        for (int i = 0; i < tabs.length; i++) tabs[i].setSelected(i == tab);
        body.removeAll();
        if (page == 2) {
            body.add(experiments, CENTER);
            experiments.load();
        } else {
            JPanel controls = Style.panel(new BorderLayout());
            controls.setPreferredSize(new Dimension(0, 49));
            controls.add(page == 0 ? modes : Style.label("Krahasimi i rezultateve", 21, true, Style.INK), WEST);
            controls.add(selectors, EAST);
            body.add(controls, NORTH);
            if (page == 0) {
                body.add(simulation, CENTER);
                render();
            } else {
                body.add(ResultsPanel.compare(graph, source.getSelectedIndex(), target.getSelectedIndex()), CENTER);
            }
        }
        body.revalidate();
        body.repaint();
    }

    private JComboBox<String> vertices(String title) {
        String[] numbers = IntStream.range(0, graph.adj.size()).mapToObj(String::valueOf).toArray(String[]::new);
        return Style.choice(title, numbers);
    }

    private JPanel graphPanel() {
        JPanel panel = Style.card(new BorderLayout(), Color.WHITE, 30);
        panel.setBorder(new EmptyBorder(2, 2, 3, 3));
        JPanel heading = Style.panel(new BorderLayout());
        heading.setBorder(new EmptyBorder(16, 20, 16, 20));
        heading.add(Style.label("Grafi i paorientuar", 17, true, Style.INK), WEST);
        String stats = graph.adj.size() + " kulme   •   " + graph.edges + " brinjë   •   "
                + GraphTraversal.components(graph) + " komponentë";
        heading.add(Style.label(stats, 13, false, Style.MUTED), EAST);
        panel.add(heading, NORTH);
        canvas.setBorder(createMatteBorder(1, 0, 1, 0, Style.LINE));
        panel.add(canvas, CENTER);
        JPanel footer = Style.panel(new BorderLayout());
        JPanel legend = Style.panel(new FlowLayout(FlowLayout.CENTER, 20, 12));
        legend.add(key("Rruga", Style.PURPLE, Style.PURPLE));
        legend.add(key("I vizituar", Style.GREEN, Style.MINT));
        legend.add(key("Aktiv", Style.GOLD, Style.CREAM));
        legend.add(key("I pavizituar", new Color(0x9DAEC6), Color.WHITE));
        footer.add(legend, NORTH);
        footer.add(playback(), SOUTH);
        panel.add(footer, SOUTH);
        return panel;
    }

    private JLabel key(String text, Color edge, Color fill) {
        JLabel label = Style.label(text, 13, false, Style.MUTED);
        label.setIcon(new Icon() {
            public int getIconWidth() { return 15; }
            public int getIconHeight() { return 15; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D p = Style.smooth(g);
                p.setColor(fill);
                p.fillOval(x + 2, y + 2, 11, 11);
                p.setStroke(new BasicStroke(1.8f));
                p.setColor(edge);
                p.drawOval(x + 2, y + 2, 11, 11);
                p.dispose();
            }
        });
        label.setIconTextGap(6);
        return label;
    }

    private JButton tool(Style.Symbol icon, String description, Runnable action) {
        JButton button = Style.button("", icon, Style.Kind.TOOL, action);
        button.setToolTipText(description);
        button.getAccessibleContext().setAccessibleName(description);
        button.setPreferredSize(new Dimension(36, 40));
        button.setBorder(null);
        return button;
    }

    private JPanel playback() {
        JPanel controls = Style.panel(new BorderLayout(12, 0));
        controls.setBorder(createCompoundBorder(createMatteBorder(1, 0, 0, 0, Style.LINE),
                createEmptyBorder(14, 12, 14, 16)));
        play.setPreferredSize(new Dimension(112, 40));
        controls.add(Style.row(3, reset, previous, play, next), WEST);
        timeline.setOpaque(false);
        timeline.getAccessibleContext().setAccessibleName("Hapi i përshkimit");
        timeline.setUI(new BasicSliderUI(timeline) {
            public void paintTrack(Graphics g) {
                Graphics2D p = Style.smooth(g);
                int y = trackRect.y + trackRect.height / 2;
                p.setColor(Style.LINE);
                p.fillRoundRect(trackRect.x, y - 3, trackRect.width, 6, 6, 6);
                p.setColor(Style.PURPLE);
                p.fillRoundRect(trackRect.x, y - 3, xPositionForValue(slider.getValue()) - trackRect.x, 6, 6, 6);
                p.dispose();
            }
            protected Dimension getThumbSize() { return new Dimension(18, 18); }
            public void paintThumb(Graphics g) {
                Graphics2D p = Style.smooth(g);
                p.setColor(Style.PURPLE);
                p.fillOval(thumbRect.x + 2, thumbRect.y + 2, 14, 14);
                p.setColor(Color.WHITE);
                p.fillOval(thumbRect.x + 6, thumbRect.y + 6, 6, 6);
                p.dispose();
            }
        });
        timeline.addChangeListener(e -> {
            if (timeline.getValue() != index) seek(timeline.getValue());
        });
        controls.add(timeline, CENTER);
        speed.setSelectedIndex(1);
        speed.addActionListener(e -> {
            int delay = new int[]{3000, 1500, 750}[speed.getSelectedIndex()];
            timer.setDelay(delay);
            timer.setInitialDelay(delay);
        });
        controls.add(Style.row(8, progress, speed), EAST);
        return controls;
    }

    private void selectAlgorithm(boolean useBfs) {
        breadth = useBfs;
        bfs.setSelected(breadth);
        dfs.setSelected(!breadth);
        updateGraph();
    }

    private void updateGraph() {
        timer.stop();
        int start = source.getSelectedIndex();
        steps.clear();
        result = breadth ? GraphTraversal.bfs(graph, start, steps) : GraphTraversal.dfs(graph, start, steps);
        // Në hapje shfaqet menjëherë rezultati i plotë.
        index = steps.size() - 1;
        timeline.getModel().setRangeProperties(index, 0, 0, index, false);
        if (page == 1) navigate(1);
        else render();
    }

    private void toggle() {
        if (timer.isRunning()) timer.stop();
        else {
            if (index == steps.size() - 1) index = 0;
            timer.start();
        }
        render();
    }

    private void advance() {
        if (index < steps.size() - 1) index++;
        if (index == steps.size() - 1) timer.stop();
        render();
    }

    private void seek(int step) {
        timer.stop();
        index = Math.max(0, Math.min(step, steps.size() - 1));
        render();
    }

    private void render() {
        int start = source.getSelectedIndex(), end = target.getSelectedIndex();
        GraphTraversal.Step step = steps.get(index);
        boolean done = index == steps.size() - 1;
        List<Integer> visited = result.order.subList(0, step.visited());
        List<Integer> path = visited.contains(end) ? result.path(end) : List.of();
        int active = done ? -1 : step.active();
        // Në BFS dy vizita të njëpasnjëshme mund të mos lidhen me brinjë.
        // Shigjeta nis te prindi. Në kthimin e DFS nis te kulmi i sapohequr.
        int from = active < 0 ? -1 : step.backtrack() ? steps.get(index - 1).active() : result.parent[active];
        canvas.showStep(start, end, active, from, visited, path);
        timeline.setValue(index);
        progress.setText("Hapi " + index + " / " + (steps.size() - 1));
        previous.setEnabled(index > 0);
        reset.setEnabled(index > 0 || timer.isRunning());
        next.setEnabled(!done);
        play.setText(timer.isRunning() ? "Pauzë" : index == 0 || done ? "Luaj" : "Vazhdo");
        play.setIcon(new Style.Glyph(timer.isRunning() ? Style.Symbol.PAUSE : Style.Symbol.PLAY, 17));
        details.removeAll();
        details.add(ResultsPanel.step(breadth, graph, result, steps, index, end));
        details.revalidate();
        details.repaint();
    }
}
