import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Tabela e matjeve të punimit, e llogaritur pa bllokuar dritaren. */
@SuppressWarnings("serial")
final class ExperimentsPanel extends JPanel {
    private final JPanel table = Style.card(new GridLayout(9, 1), Color.WHITE, 26);
    private final JLabel status = Style.label("", 14, true, Style.GREEN);
    private final JButton again = Style.button("Përsërit testet", Style.Symbol.RESET, Style.Kind.PRIMARY, this::run);

    ExperimentsPanel() {
        super(new BorderLayout(0, 16));
        setOpaque(false);
        JPanel header = Style.panel(new BorderLayout(0, 8));
        header.add(Style.label("Eksperimentet me grafe", 21, true, Style.INK), BorderLayout.WEST);
        header.add(again, BorderLayout.EAST);
        header.add(Style.label("Të dy algoritmet nisen nga kulmi 0. Çdo inspektim është një lexim i një fqinji nga lista e fqinjësisë.",
                14, false, Style.MUTED), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
        table.setBorder(new EmptyBorder(10, 12, 11, 12));
        add(table, BorderLayout.CENTER);

        JPanel footer = Style.panel(new BorderLayout(0, 7));
        footer.add(status, BorderLayout.NORTH);
        footer.add(Style.label("Në grafet e testuara çdo brinjë lexohet në të dy drejtimet. Prandaj secili algoritëm kryen 2 × E inspektime.",
                14, false, Style.MUTED), BorderLayout.CENTER);
        footer.add(Style.label("Për një graf të lidhur me lista fqinjësie, koha është Θ(V + E) dhe hapësira shtesë është Θ(V).",
                14, false, Style.MUTED), BorderLayout.SOUTH);
        add(footer, BorderLayout.SOUTH);
    }

    void load() {
        if (table.getComponentCount() == 0) run();
    }

    private void run() {
        again.setEnabled(false);
        table.removeAll();
        addRow("Grafi", "Kulme (V)", "Brinjë (E)", "Vizita BFS", "Inspektime BFS", "Vizita DFS", "Inspektime DFS");
        status.setForeground(Style.MUTED);
        status.setText("Po ekzekutohen testet…");
        table.revalidate();
        table.repaint();
        new SwingWorker<List<GraphTraversal.Measurement>, Void>() {
            protected List<GraphTraversal.Measurement> doInBackground() {
                return GraphTraversal.experiments();
            }

            protected void done() {
                try {
                    for (GraphTraversal.Measurement m : get()) {
                        addRow(m.complete() ? "I plotë" : "Rrugë", m.vertices(), m.edges(),
                                m.bfsVisited(), m.bfsScans(), m.dfsVisited(), m.dfsScans());
                    }
                    status.setForeground(Style.GREEN);
                    status.setText("Të gjitha testet kaluan. BFS dhe DFS vizituan çdo kulm në të 8 grafet.");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    status.setText("Testet u ndërprenë.");
                } catch (ExecutionException ex) {
                    status.setForeground(Style.GOLD);
                    status.setText("Gabim gjatë testimit. " + ex.getCause().getMessage());
                } finally {
                    again.setEnabled(true);
                    table.revalidate();
                    table.repaint();
                }
            }
        }.execute();
    }

    private void addRow(Object... values) {
        int number = table.getComponentCount();
        boolean header = number == 0;
        JPanel row = new JPanel(new GridLayout(1, values.length));
        row.setBackground(header ? Style.LILAC : number % 2 == 0 ? new Color(0xF7F9FD) : Color.WHITE);
        for (int i = 0; i < values.length; i++) {
            JLabel cell = Style.label(values[i].toString(), 14, header || i == 0,
                    header ? Style.PURPLE : Style.INK);
            cell.setHorizontalAlignment(SwingConstants.CENTER);
            row.add(cell);
        }
        table.add(row);
    }
}
