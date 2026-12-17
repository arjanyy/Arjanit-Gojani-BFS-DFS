import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Rendi i vizitës, rruga e rindërtuar dhe shpjegimi i gjendjes së algoritmit. */
final class ResultsPanel {
    static JPanel step(boolean bfs, GraphTraversal.Graph graph, GraphTraversal.Result result,
                       List<GraphTraversal.Step> steps, int index, int target) {
        GraphTraversal.Step step = steps.get(index);
        boolean done = index == steps.size() - 1;
        JPanel state = Style.panel(new BorderLayout(0, 9));
        JPanel heading = Style.panel(new BorderLayout());
        heading.add(title(bfs ? "Radha (FIFO)" : "Stiva (LIFO)"), BorderLayout.WEST);
        heading.add(step.pending().isEmpty() ? Style.label("Bosh", 14, true, Style.MUTED)
                : numbers(step.pending(), Style.INK, Style.PAGE, false), BorderLayout.EAST);
        state.add(heading, BorderLayout.NORTH);
        state.add(paragraph(explain(bfs, steps, index, result), 3), BorderLayout.CENTER);
        return card(bfs, graph, result, step.visited(), target, done, state, false);
    }

    private static String explain(boolean bfs, List<GraphTraversal.Step> steps, int index,
                                  GraphTraversal.Result result) {
        int start = result.order.get(0);
        if (index == 0) {
            return bfs ? "Nisim nga kulmi " + start + ". Në radhë, kulmi që hyn i pari del i pari."
                    : "Nisim nga kulmi " + start + ". Në stivë, kulmi që hyn i fundit del i pari.";
        }
        GraphTraversal.Step step = steps.get(index);
        int v = step.active();
        if (index == steps.size() - 1) {
            String end = bfs ? "Radha u zbraz. " : "Stiva u zbraz. ";
            return end + (result.order.size() == 1 ? "Kulmi 6 është i izoluar dhe nuk ka fqinjë."
                    : "Përshkimi përfundoi. Kulmi 6 nuk u vizitua sepse është i izoluar.");
        }
        if (bfs) {
            List<Integer> added = step.pending().stream().filter(u -> result.parent[u] == v).toList();
            String action = "Kulmi " + v + " del nga radha. ";
            if (added.isEmpty()) return action + "Të gjithë fqinjët e tij janë zbuluar më parë.";
            if (added.size() == 1) return action + "Fqinji " + added.get(0) + " shtohet në fund të radhës.";
            return action + "Në fund të radhës shtohen fqinjët "
                    + added.stream().map(String::valueOf).collect(Collectors.joining(" dhe ")) + ".";
        }
        if (step.backtrack()) {
            int from = steps.get(index - 1).active();
            return "Kulmi " + from + " nuk ka më fqinjë të rinj. E heqim nga stiva dhe kthehemi te " + v + ".";
        }
        if (v == start) return "Vendosim kulmin " + start + " në stivë dhe e shënojmë si të vizituar.";
        return "Nga kulmi " + result.parent[v] + " kalojmë te fqinji i pavizituar " + v
                + ". E vendosim në majë të stivës, në të djathtë.";
    }

    static JPanel compare(GraphTraversal.Graph graph, int start, int target) {
        GraphTraversal.Result b = GraphTraversal.bfs(graph, start);
        GraphTraversal.Result d = GraphTraversal.dfs(graph, start);
        JPanel pair = Style.panel(new GridLayout(1, 2, 20, 0));
        pair.add(card(true, graph, b, b.order.size(), target, true, summary(true, b), true));
        pair.add(card(false, graph, d, d.order.size(), target, true, summary(false, d), true));

        int difference = d.distance[target] - b.distance[target];
        String message;
        if (start == target) message = "Nisja dhe caku përkojnë. Rruga përmban vetëm kulmin " + start + " dhe ka 0 brinjë.";
        else if (b.distance[target] == -1) message = "Nuk ka rrugë ndërmjet " + start + " dhe " + target
                + ", sepse kulmi 6 është i izoluar.";
        else if (difference == 0) message = "Të dyja rrugët kanë të njëjtën gjatësi në këtë rast. Vetëm BFS garanton gjatësinë minimale.";
        else message = "Për të arritur nga " + start + " te " + target + ", BFS përdor " + difference
                + " brinjë më pak se DFS.";
        JPanel comparison = Style.panel(new BorderLayout(0, 14));
        comparison.add(pair, BorderLayout.CENTER);
        JPanel note = Style.card(new BorderLayout(), Style.LILAC, 22);
        note.setBorder(new EmptyBorder(15, 20, 15, 20));
        note.add(Style.label(message, 14, true, Style.PURPLE));
        comparison.add(note, BorderLayout.SOUTH);
        return comparison;
    }

    private static JPanel summary(boolean bfs, GraphTraversal.Result result) {
        JPanel section = Style.panel(new BorderLayout(0, 7));
        section.add(heading(bfs ? "Radha (FIFO)" : "Stiva (LIFO)", result.scans + " inspektime"),
                BorderLayout.NORTH);
        section.add(paragraph(bfs ? "Kulmi që hyn i pari në radhë del i pari. Fqinjët e rinj shtohen në fund të radhës."
                : "Kulmi që hyn i fundit në stivë del i pari. Kështu DFS kthehet te dega e mëparshme.", 2));
        return section;
    }

    private static JPanel card(boolean bfs, GraphTraversal.Graph graph, GraphTraversal.Result result,
                               int count, int target, boolean done, JPanel state, boolean comparing) {
        JPanel card = Style.card(new GridBagLayout(), Color.WHITE, 30);
        card.setBorder(new EmptyBorder(6, 22, 7, 22));
        JPanel explanation = Style.panel(new BorderLayout(12, 10));
        JLabel icon = Style.label("", 14, true, Style.PURPLE);
        icon.setIcon(new Style.Glyph(bfs ? Style.Symbol.BFS : Style.Symbol.DFS, 27));
        JPanel square = Style.card(new GridBagLayout(), Style.LILAC, 18);
        square.setPreferredSize(new Dimension(48, 48));
        square.add(icon);
        explanation.add(square, BorderLayout.WEST);
        JPanel titles = Style.panel(new GridLayout(2, 1));
        titles.add(Style.label(bfs ? "Kërkimi në gjerësi" : "Kërkimi në thellësi", 18, true, Style.INK));
        titles.add(Style.label(bfs ? "Breadth-First Search" : "Depth-First Search", 13, false, Style.MUTED));
        explanation.add(titles, BorderLayout.CENTER);
        explanation.add(paragraph(bfs
                ? "BFS viziton kulmet nivel pas niveli. Në një graf pa pesha gjen rrugën me më pak brinjë."
                : "DFS ndjek një degë në thellësi dhe pastaj kthehet prapa. Rruga mund të jetë më e gjatë.",
                comparing ? 2 : 3), BorderLayout.SOUTH);
        section(card, explanation, 0);

        List<Integer> visited = result.order.subList(0, count);
        JPanel order = Style.panel(new BorderLayout(0, 12));
        order.add(heading("Rendi i vizitës", count + " nga " + graph.adj.size() + " kulme"), BorderLayout.NORTH);
        order.add(visited.isEmpty() ? Style.label("Ende asnjë kulm", 14, false, Style.MUTED)
                : numbers(visited, Style.GREEN, Style.MINT, true));
        section(card, order, 1);

        List<Integer> path = visited.contains(target) ? result.path(target) : List.of();
        JPanel route = Style.panel(new BorderLayout(0, 12));
        route.add(heading(bfs ? "Rruga më e shkurtër" : "Rruga e gjetur",
                path.isEmpty() ? "" : (path.size() - 1) + " brinjë"), BorderLayout.NORTH);
        if (path.isEmpty()) {
            String message = done ? "Nuk ka rrugë nga " + result.order.get(0) + " te " + target + "."
                    : "Kulmi " + target + " ende nuk është vizituar.";
            route.add(Style.label(message, 14, false, done ? Style.GOLD : Style.MUTED));
        } else {
            route.add(numbers(path, Color.WHITE, Style.PURPLE, true));
        }
        section(card, route, 2);
        section(card, state, 3);
        return card;
    }

    private static void section(JPanel card, JPanel content, int position) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = position;
        c.weightx = 1;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        JPanel wrap = Style.panel(new GridBagLayout());
        if (position > 0) wrap.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Style.LINE));
        card.add(wrap, c);
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 5, 0);
        wrap.add(content, c);
    }

    private static JLabel title(String name) {
        return Style.label(name, 16, true, Style.INK);
    }

    private static JPanel heading(String name, String detail) {
        JPanel heading = Style.panel(new BorderLayout());
        heading.add(title(name), BorderLayout.WEST);
        heading.add(Style.label(detail, 13, true, Style.MUTED), BorderLayout.EAST);
        return heading;
    }

    private static JTextArea paragraph(String text, int rows) {
        JTextArea area = new JTextArea(text, rows, 20);
        area.setFont(Style.font(14, false));
        area.setForeground(Style.MUTED);
        area.setBorder(null);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        area.setFocusable(false);
        return area;
    }

    private static JPanel numbers(List<Integer> list, Color ink, Color fill, boolean arrows) {
        JPanel row = Style.panel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        int size = arrows ? 34 : 26;
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                JLabel separator = Style.label(arrows ? "→" : "", 16, false, Style.MUTED);
                separator.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
                separator.setHorizontalAlignment(SwingConstants.CENTER);
                separator.setPreferredSize(new Dimension(arrows ? 23 : 4, size));
                row.add(separator);
            }
            JPanel badge = Style.card(new GridBagLayout(), fill, arrows ? size : 11);
            badge.setPreferredSize(new Dimension(size, size));
            badge.add(Style.label(list.get(i).toString(), arrows ? 15 : 13, true, ink));
            row.add(badge);
        }
        return row;
    }
}
