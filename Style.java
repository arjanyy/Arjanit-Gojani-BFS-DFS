import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;

/** Ngjyrat dhe kontrollet e përbashkëta të ndërfaqes Swing. */
final class Style {
    static final Color INK = new Color(0x18253E), MUTED = new Color(0x53647F),
            PAGE = new Color(0xF3F5FA), LINE = new Color(0xDFE5EF),
            PURPLE = new Color(0x5646DB), LILAC = new Color(0xEFEEFF),
            GREEN = new Color(0x087D68), MINT = new Color(0xD9F7EF),
            GOLD = new Color(0xB55C06), CREAM = new Color(0xFFF0CB);
    private static final String FAMILY = new Font("Noto Sans", 0, 14).getFamily().equals("Dialog")
            ? Font.SANS_SERIF : "Noto Sans";

    static Font font(int size, boolean bold) {
        return new Font(FAMILY, bold ? Font.BOLD : Font.PLAIN, size);
    }

    static Graphics2D smooth(Graphics g) {
        Graphics2D pen = (Graphics2D) g.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pen.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return pen;
    }

    static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, bold));
        label.setForeground(color);
        return label;
    }

    static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JPanel row(int gap, Component... items) {
        JPanel panel = panel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        for (Component item : items) panel.add(item);
        return panel;
    }

    static JPanel card(LayoutManager layout, Color color, int radius) {
        JPanel card = new JPanel(layout) {
            protected void paintComponent(Graphics g) {
                Graphics2D pen = smooth(g);
                int w = getWidth() - 1, h = getHeight() - 1;
                pen.setColor(color);
                pen.fillRoundRect(0, 0, w, h, radius, radius);
                if (color.equals(Color.WHITE)) {
                    pen.setColor(LINE);
                    pen.drawRoundRect(1, 1, w - 1, h - 1, radius, radius);
                }
                pen.dispose();
            }
        };
        card.setOpaque(false);
        return card;
    }

    enum Kind { TAB, MODE, PRIMARY, TOOL }
    enum Symbol { GRAPH, COMPARE, CHART, RESET, BACK, PLAY, PAUSE, NEXT, BFS, DFS, DOWN }

    // Ikona vektoriale që mbeten të qarta edhe në ekrane me shkallëzim.
    record Glyph(Symbol symbol, int size) implements Icon {
        public int getIconWidth() { return size; }
        public int getIconHeight() { return size; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = smooth(g);
            p.translate(x, y);
            p.scale(size / 24.0, size / 24.0);
            p.setColor(c.isEnabled() ? c.getForeground() : new Color(0xB7C0D1));
            p.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (symbol) {
                case GRAPH -> {
                    p.drawLine(6, 15, 11, 7);
                    p.drawLine(14, 7, 18, 12);
                    p.drawLine(8, 17, 16, 15);
                    p.drawOval(2, 15, 6, 6);
                    p.drawOval(9, 2, 6, 6);
                    p.drawOval(16, 11, 6, 6);
                }
                case COMPARE -> {
                    p.drawRoundRect(2, 4, 8, 16, 3, 3);
                    p.drawRoundRect(14, 4, 8, 16, 3, 3);
                }
                case CHART -> {
                    p.drawLine(3, 21, 21, 21);
                    p.drawLine(6, 16, 6, 10);
                    p.drawLine(12, 16, 12, 4);
                    p.drawLine(18, 16, 18, 7);
                }
                case RESET -> {
                    p.drawArc(4, 4, 16, 16, 165, -300);
                    p.drawPolyline(new int[]{3,3,8}, new int[]{5,10,10}, 3);
                }
                case BACK, NEXT -> {
                    if (symbol == Symbol.BACK) { p.translate(24, 0); p.scale(-1, 1); }
                    p.drawLine(19, 5, 19, 19);
                    p.drawPolygon(new int[]{5,15,5}, new int[]{5,12,19}, 3);
                }
                case PLAY -> p.fillPolygon(new int[]{5,21,5}, new int[]{3,12,21}, 3);
                case PAUSE -> {
                    p.fillRoundRect(5, 4, 5, 16, 2, 2);
                    p.fillRoundRect(14, 4, 5, 16, 2, 2);
                }
                case DOWN -> p.drawPolyline(new int[]{6,12,18}, new int[]{9,15,9}, 3);
                case BFS, DFS -> {
                    p.drawPolyline(new int[]{4,4,20,20}, new int[]{15,10,10,15}, 4);
                    p.drawLine(12, 6, 12, 15);
                    p.fillOval(9, 1, 6, 6);
                    if (symbol == Symbol.DFS) p.fillOval(1, 15, 6, 6);
                    else p.drawOval(2, 16, 4, 4);
                    p.drawOval(10, 16, 4, 4);
                    p.drawOval(18, 16, 4, 4);
                }
            }
            p.dispose();
        }
    }

    static JButton button(String text, Symbol symbol, Kind kind, Runnable action) {
        JButton button = new JButton(text, new Glyph(symbol, 19)) {
            protected void paintComponent(Graphics g) {
                Graphics2D p = smooth(g);
                int w = getWidth(), h = getHeight();
                boolean hover = isEnabled() && getModel().isRollover();
                if (kind == Kind.TAB) {
                    setForeground(isSelected() || hover ? PURPLE : MUTED);
                    if (isSelected()) {
                        p.setColor(PURPLE);
                        p.fillRoundRect(6, h - 4, w - 12, 4, 4, 4);
                    }
                } else if (kind == Kind.PRIMARY || isSelected()) {
                    setForeground(Color.WHITE);
                    p.setColor(hover ? PURPLE.darker() : PURPLE);
                    p.fillRoundRect(0, 0, w, h, 17, 17);
                } else {
                    setForeground(hover ? PURPLE : INK);
                    if (hover) {
                        p.setColor(LILAC);
                        p.fillRoundRect(0, 0, w, h, 16, 16);
                    }
                }
                if (hasFocus()) {
                    p.setColor(new Color(0xAA9CF7));
                    p.setStroke(new BasicStroke(2));
                    p.drawRoundRect(2, 2, w - 4, h - 4, 14, 14);
                }
                super.paintComponent(p);
                p.dispose();
            }
        };
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setFont(font(14, true));
        button.setBorder(new EmptyBorder(8, 13, 8, 13));
        button.setIconTextGap(8);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> action.run());
        return button;
    }

    static JComboBox<String> choice(String description, String... values) {
        JComboBox<String> box = new JComboBox<>(values);
        box.setFont(font(14, true));
        box.setForeground(INK);
        box.setBackground(Color.WHITE);
        box.setBorder(new EmptyBorder(0, 8, 0, 4));
        box.setPreferredSize(new Dimension(80, 40));
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        box.getAccessibleContext().setAccessibleName(description);
        box.setToolTipText(description);
        box.setUI(new BasicComboBoxUI() {
            protected JButton createArrowButton() {
                squareButton = false;
                JButton b = new JButton(new Glyph(Symbol.DOWN, 16));
                b.setPreferredSize(new Dimension(24, 20));
                b.setForeground(MUTED);
                b.setBorder(null);
                b.setContentAreaFilled(false);
                return b;
            }
            public void paint(Graphics graphics, JComponent c) {
                Graphics2D p = smooth(graphics);
                int w = c.getWidth() - 1, h = c.getHeight() - 1;
                p.setColor(Color.WHITE);
                p.fillRoundRect(0, 0, w, h, 16, 16);
                p.setColor(c.hasFocus() ? PURPLE : new Color(0xCBD4E3));
                p.drawRoundRect(1, 1, w - 1, h - 1, 16, 16);
                Rectangle area = rectangleForCurrentValue();
                area.grow(0, -4);
                paintCurrentValue(p, area, false);
                p.dispose();
            }
        });
        box.setOpaque(false);
        ((JLabel) box.getRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        return box;
    }
}
