import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * MathCoreApp  –  Swing GUI
 * Equivalent of index.html + calculate.html (MathCore Newton-Raphson Calculator).
 *
 * Compile & run:
 *   javac NewtonRaphsonCalculator.java MathCoreApp.java
 *   java MathCoreApp
 */
public class MathCoreApp extends JFrame {

    // ── colour palette (mirrors CSS variables) ──────────────────────────────
    static final Color PRIMARY       = new Color(0x0A2540);
    static final Color PRIMARY_LIGHT = new Color(0x1A3A5C);
    static final Color ACCENT        = new Color(0x00D4FF);
    static final Color SUCCESS       = new Color(0x10B981);
    static final Color BG_SECONDARY  = new Color(0xF8FAFC);
    static final Color BORDER        = new Color(0xE5E7EB);
    static final Color TEXT_SECOND   = new Color(0x6B7280);

    // ── widgets ──────────────────────────────────────────────────────────────
    private JTextField  tfFunction;
    private JTextField  tfGuess;
    private JSpinner    spIterations;
    private JButton     btnCalculate;
    private JButton     btnReset;

    // results panel
    private JPanel      pnlResults;
    private JLabel      lblFinalRoot;
    private JLabel      lblTotalIter;
    private JLabel      lblFinalErr;
    private JLabel      lblFinalFx;
    private JTable      table;
    private DefaultTableModel tableModel;
    private JPanel      pnlIterCards;
    private JScrollPane scrollResults;

    // ── example presets ──────────────────────────────────────────────────────
    private static final String[][] EXAMPLES = {
        {"x^2 - 4",           "1",    "5",  "Find √4 = 2"},
        {"x^3 - x - 2",       "1.5",  "7",  "Cubic root"},
        {"cos(x) - x",        "1",    "10", "Transcendental"},
        {"x^2 - 2*x - 3",     "4",    "5",  "Quadratic roots"},
        {"sin(x) - x/2",      "2",    "10", "Sine equation"},
        {"x^3 - 2*x^2 - 5",   "3",    "8",  "Another cubic"},
    };

    // ─────────────────────────────────────────────────────────────────────────
    public MathCoreApp() {
        super("MathCore – Newton-Raphson Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 640));
        setPreferredSize(new Dimension(1200, 760));

        buildUI();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ── UI construction ───────────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG_SECONDARY);

        root.add(buildNavBar(),    BorderLayout.NORTH);
        root.add(buildMainPanel(), BorderLayout.CENTER);

        setContentPane(root);
    }

    // nav bar
    private JPanel buildNavBar() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(Color.WHITE);
        nav.setBorder(new MatteBorder(0, 0, 1, 0, BORDER));
        nav.setPreferredSize(new Dimension(0, 56));

        JPanel inner = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        inner.setBackground(Color.WHITE);

        // logo icon
        JLabel icon = new JLabel("∫");
        icon.setOpaque(true);
        icon.setBackground(ACCENT);
        icon.setForeground(Color.WHITE);
        icon.setFont(new Font("Serif", Font.BOLD, 20));
        icon.setPreferredSize(new Dimension(36, 36));
        icon.setHorizontalAlignment(SwingConstants.CENTER);
        icon.setBorder(new EmptyBorder(0, 0, 0, 0));

        JLabel title = new JLabel("MathCore");
        title.setFont(new Font("Serif", Font.BOLD, 20));
        title.setForeground(PRIMARY);

        JLabel subtitle = new JLabel(" – Newton-Raphson Calculator");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_SECOND);

        inner.add(icon);
        inner.add(title);
        inner.add(subtitle);
        nav.add(inner, BorderLayout.WEST);
        return nav;
    }

    // main two-column layout
    private JSplitPane buildMainPanel() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildInputPanel(), buildResultsScroll());
        split.setDividerLocation(400);
        split.setResizeWeight(0.0);
        split.setBorder(new EmptyBorder(16, 16, 16, 16));
        split.setBackground(BG_SECONDARY);
        return split;
    }

    // ── LEFT: calculator card ─────────────────────────────────────────────────
    private JScrollPane buildInputPanel() {
        JPanel card = card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(360, 0));

        card.add(sectionTitle("Calculator"));
        card.add(Box.createVerticalStrut(12));

        // function input
        card.add(label("f(x)  –  Function"));
        tfFunction = styledField("x^2 - 4");
        card.add(tfFunction);
        card.add(hint("Use x as variable. Examples: x^2-4, sin(x)-x/2, x^3-x-2"));
        card.add(Box.createVerticalStrut(12));

        // initial guess
        card.add(label("Initial Guess  (x₀)"));
        tfGuess = styledField("1");
        card.add(tfGuess);
        card.add(Box.createVerticalStrut(12));

        // iterations
        card.add(label("Number of Iterations"));
        spIterations = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
        spIterations.setFont(monoFont(14));
        spIterations.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        card.add(spIterations);
        card.add(Box.createVerticalStrut(16));

        // calculate button
        btnCalculate = accentButton("Calculate");
        btnCalculate.addActionListener(e -> onCalculate());
        card.add(btnCalculate);
        card.add(Box.createVerticalStrut(8));

        // reset button
        btnReset = new JButton("Reset");
        btnReset.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btnReset.setForeground(TEXT_SECOND);
        btnReset.setBackground(Color.WHITE);
        btnReset.setBorder(new LineBorder(BORDER, 1, true));
        btnReset.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnReset.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnReset.addActionListener(e -> onReset());
        card.add(btnReset);

        card.add(Box.createVerticalStrut(20));
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(12));
        card.add(label("Quick Examples"));
        card.add(Box.createVerticalStrut(8));

        for (String[] ex : EXAMPLES) {
            JButton b = new JButton("<html><b>" + ex[3] + "</b><br>"
                    + "<small>" + ex[0] + ", x₀=" + ex[1] + "</small></html>");
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setBackground(BG_SECONDARY);
            b.setForeground(PRIMARY);
            b.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(6, 10, 6, 10)));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            final String[] cap = ex;
            b.addActionListener(ev -> loadExample(cap[0], cap[1], Integer.parseInt(cap[2])));
            card.add(b);
            card.add(Box.createVerticalStrut(6));
        }

        card.add(Box.createVerticalGlue());

        JScrollPane sp = new JScrollPane(card);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(12);
        return sp;
    }

    // ── RIGHT: results area ───────────────────────────────────────────────────
    private JScrollPane buildResultsScroll() {
        pnlResults = new JPanel();
        pnlResults.setLayout(new BoxLayout(pnlResults, BoxLayout.Y_AXIS));
        pnlResults.setBackground(BG_SECONDARY);
        pnlResults.setBorder(new EmptyBorder(0, 12, 0, 0));

        // Welcome message shown before first calculation
        JPanel welcome = welcomePanel();
        pnlResults.add(welcome);

        scrollResults = new JScrollPane(pnlResults);
        scrollResults.setBorder(BorderFactory.createEmptyBorder());
        scrollResults.getVerticalScrollBar().setUnitIncrement(16);
        return scrollResults;
    }

    private JPanel welcomePanel() {
        JPanel p = card();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(sectionTitle("Welcome to MathCore"));
        p.add(Box.createVerticalStrut(8));
        JLabel sub = new JLabel("Enter a function and initial guess on the left, then click Calculate.");
        sub.setForeground(TEXT_SECOND);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setAlignmentX(LEFT_ALIGNMENT);
        p.add(sub);
        return p;
    }

    // ── actions ───────────────────────────────────────────────────────────────
    private void onCalculate() {
        String funcStr = tfFunction.getText().trim();
        String guessStr = tfGuess.getText().trim();

        if (funcStr.isEmpty()) { alert("Please enter a function."); tfFunction.requestFocus(); return; }
        if (guessStr.isEmpty()) { alert("Please enter an initial guess."); tfGuess.requestFocus(); return; }

        double x0;
        try {
            x0 = Double.parseDouble(guessStr);
        } catch (NumberFormatException ex) {
            alert("Initial guess must be a valid number."); tfGuess.requestFocus(); return;
        }

        int maxIter = (int) spIterations.getValue();

        try {
            NewtonRaphsonCalculator.Result result =
                    NewtonRaphsonCalculator.compute(funcStr, x0, maxIter);
            displayResults(result, funcStr);
        } catch (Exception ex) {
            alert("Calculation Error: " + ex.getMessage());
        }
    }

    private void onReset() {
        tfFunction.setText("x^2 - 4");
        tfGuess.setText("1");
        spIterations.setValue(5);
        pnlResults.removeAll();
        pnlResults.add(welcomePanel());
        pnlResults.revalidate();
        pnlResults.repaint();
    }

    private void loadExample(String func, String guess, int iters) {
        tfFunction.setText(func);
        tfGuess.setText(guess);
        spIterations.setValue(iters);
        onCalculate();
    }

    // ── results rendering ─────────────────────────────────────────────────────
    private void displayResults(NewtonRaphsonCalculator.Result result, String funcStr) {
        List<NewtonRaphsonCalculator.Iteration> iters = result.iterations;
        NewtonRaphsonCalculator.Iteration last = iters.get(iters.size() - 1);

        pnlResults.removeAll();

        // ── Summary card ──────────────────────────────────────────────────────
        JPanel summary = card();
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        JLabel title = new JLabel("Results");
        title.setFont(new Font("Serif", Font.BOLD, 20));
        title.setForeground(PRIMARY);
        JLabel badge = new JLabel("  Completed ✓  ");
        badge.setOpaque(true); badge.setBackground(SUCCESS); badge.setForeground(Color.WHITE);
        badge.setFont(new Font("SansSerif", Font.BOLD, 12));
        badge.setBorder(new EmptyBorder(4, 8, 4, 8));
        headerRow.add(title, BorderLayout.WEST);
        headerRow.add(badge, BorderLayout.EAST);
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        summary.add(headerRow);
        summary.add(Box.createVerticalStrut(12));

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 10, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        statsRow.add(statBox("Final Root",        String.format("%.6f", result.finalRoot)));
        statsRow.add(statBox("Total Iterations",  String.valueOf(result.totalIterations)));
        statsRow.add(statBox("Final Error",       String.format("%.4e", last.error)));
        double finalFx = NewtonRaphsonCalculator.evaluate(funcStr, result.finalRoot);
        statsRow.add(statBox("f(root)",           String.format("%.4e", finalFx)));
        summary.add(statsRow);
        summary.add(Box.createVerticalStrut(16));

        // Table
        String[] cols = {"n", "xₙ", "f(xₙ)", "f'(xₙ)", "xₙ₊₁", "Error"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (NewtonRaphsonCalculator.Iteration it : iters) {
            tableModel.addRow(new Object[]{
                it.n,
                String.format("%.6f", it.xn),
                String.format("%.6f", it.fx),
                String.format("%.6f", it.fpx),
                String.format("%.6f", it.xn1),
                String.format("%.4e", it.error)
            });
        }
        table = new JTable(tableModel);
        table.setFont(monoFont(13));
        table.setRowHeight(28);
        table.getTableHeader().setBackground(BG_SECONDARY);
        table.getTableHeader().setForeground(PRIMARY);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.setGridColor(BORDER);
        // Highlight last row
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (row == t.getRowCount() - 1) {
                    c.setBackground(new Color(0xD1FAE5));
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : BG_SECONDARY);
                }
                return c;
            }
        });
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        tableScroll.setBorder(new LineBorder(BORDER));
        summary.add(tableScroll);

        pnlResults.add(summary);
        pnlResults.add(Box.createVerticalStrut(16));

        // ── Iteration cards ───────────────────────────────────────────────────
        JPanel iterHeader = new JPanel(new FlowLayout(FlowLayout.LEFT));
        iterHeader.setOpaque(false);
        JLabel iterTitle = new JLabel("Step-by-Step Iterations");
        iterTitle.setFont(new Font("Serif", Font.BOLD, 18));
        iterTitle.setForeground(PRIMARY);
        iterHeader.add(iterTitle);
        pnlResults.add(iterHeader);
        pnlResults.add(Box.createVerticalStrut(8));

        for (int i = 0; i < iters.size(); i++) {
            pnlResults.add(buildIterationCard(iters.get(i), funcStr,
                    i == iters.size() - 1, result.totalIterations));
            pnlResults.add(Box.createVerticalStrut(12));
        }

        pnlResults.revalidate();
        pnlResults.repaint();
        SwingUtilities.invokeLater(() ->
            scrollResults.getVerticalScrollBar().setValue(0));
    }

    private JPanel buildIterationCard(NewtonRaphsonCalculator.Iteration it,
                                      String funcStr, boolean isFinal, int total) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(isFinal ? new Color(0xF0FDF4) : Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(isFinal ? SUCCESS : BORDER, 2, true),
            new EmptyBorder(14, 16, 14, 16)));

        // header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        hdr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        JLabel num = new JLabel("Iteration " + it.n);
        num.setFont(new Font("Serif", Font.BOLD, 16));
        num.setForeground(PRIMARY);
        JLabel bdg = new JLabel(isFinal ? " Final " : " Step " + it.n + " ");
        bdg.setOpaque(true);
        bdg.setBackground(isFinal ? SUCCESS : ACCENT);
        bdg.setForeground(Color.WHITE);
        bdg.setFont(new Font("SansSerif", Font.BOLD, 11));
        bdg.setBorder(new EmptyBorder(2, 6, 2, 6));
        hdr.add(num, BorderLayout.WEST);
        hdr.add(bdg, BorderLayout.EAST);
        card.add(hdr);
        card.add(Box.createVerticalStrut(10));
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(10));

        // Steps
        card.add(stepBox("Step 1: Function",
            "f(x) = " + funcStr,
            "This is the original function we need to find the root for."));

        card.add(Box.createVerticalStrut(8));
        card.add(stepBox("Step 2: Evaluate f(x" + it.n + ") at x = " + fmt4(it.xn),
            String.format("f(%.4f) = %.4f", it.xn, it.fx),
            String.format("Substituting x = %.4f into f(x).", it.xn)));

        card.add(Box.createVerticalStrut(8));
        card.add(stepBox("Step 3: Numerical Derivative at x" + it.n,
            String.format("f'(%.4f) = %.4f", it.xn, it.fpx),
            "Computed using central difference: f'(x) ≈ [f(x+h) − f(x−h)] / 2h"));

        card.add(Box.createVerticalStrut(8));
        card.add(stepBox("Step 4: Apply Newton-Raphson Formula",
            String.format("x%d = %.4f − (%.4f) / (%.4f) = %.4f",
                it.n + 1, it.xn, it.fx, it.fpx, it.xn1),
            String.format("New approximation: x%d = %.6f", it.n + 1, it.xn1)));

        card.add(Box.createVerticalStrut(10));

        // values grid
        JPanel grid = new JPanel(new GridLayout(1, 4, 8, 0));
        grid.setOpaque(false);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        grid.add(valBox("xₙ",    fmt4(it.xn)));
        grid.add(valBox("xₙ₊₁", fmt4(it.xn1)));
        grid.add(valBox("f(xₙ)", fmt4(it.fx)));
        grid.add(valBox("f'(xₙ)",fmt4(it.fpx)));
        card.add(grid);

        card.add(Box.createVerticalStrut(10));

        // convergence info
        JPanel conv = new JPanel(new BorderLayout());
        conv.setBackground(isFinal ? new Color(0xD1FAE5) : new Color(0xE0F9FF));
        conv.setBorder(new CompoundBorder(
            new MatteBorder(0, 4, 0, 0, isFinal ? SUCCESS : ACCENT),
            new EmptyBorder(8, 10, 8, 10)));
        conv.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        String msg = isFinal
            ? String.format("✓ Final Iteration! After %d iterations, root ≈ %.6f, Error = %.4e",
                total, it.xn1, it.error)
            : String.format("→ Continue to Iteration %d with x%d = %.4f",
                it.n + 1, it.n + 1, it.xn1);
        JLabel convLbl = new JLabel("<html>" + msg + "</html>");
        convLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        convLbl.setForeground(PRIMARY);
        conv.add(convLbl, BorderLayout.CENTER);
        card.add(conv);

        return card;
    }

    // ── helper widgets ────────────────────────────────────────────────────────
    private static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(16, 16, 16, 16)));
        p.setAlignmentX(LEFT_ALIGNMENT);
        return p;
    }

    private static JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Serif", Font.BOLD, 18));
        l.setForeground(PRIMARY);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(new Color(0x1A1A1A));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static JLabel hint(String text) {
        JLabel l = new JLabel("<html><small>" + text + "</small></html>");
        l.setFont(new Font("SansSerif", Font.PLAIN, 11));
        l.setForeground(TEXT_SECOND);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static JTextField styledField(String placeholder) {
        JTextField f = new JTextField(placeholder);
        f.setFont(monoFont(14));
        f.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(6, 10, 6, 10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return f;
    }

    private static JButton accentButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 15));
        b.setForeground(Color.WHITE);
        b.setBackground(ACCENT);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(new Color(0x0099CC)); }
            @Override public void mouseExited(MouseEvent e)  { b.setBackground(ACCENT); }
        });
        return b;
    }

    private static JPanel statBox(String labelText, String value) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG_SECONDARY);
        p.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(10, 12, 10, 12)));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(TEXT_SECOND);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel val = new JLabel(value);
        val.setFont(monoFont(16));
        val.setForeground(PRIMARY);
        val.setAlignmentX(LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(val);
        return p;
    }

    private static JPanel stepBox(String stepLabel, String formula, String explanation) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG_SECONDARY);
        p.setBorder(new CompoundBorder(
            new MatteBorder(0, 4, 0, 0, ACCENT),
            new EmptyBorder(8, 10, 8, 10)));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel lbl = new JLabel(stepLabel);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(PRIMARY);
        lbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel frm = new JLabel(formula);
        frm.setFont(monoFont(13));
        frm.setForeground(new Color(0x1A1A1A));
        frm.setAlignmentX(LEFT_ALIGNMENT);

        JLabel exp = new JLabel("<html><small>" + explanation + "</small></html>");
        exp.setFont(new Font("SansSerif", Font.PLAIN, 12));
        exp.setForeground(TEXT_SECOND);
        exp.setAlignmentX(LEFT_ALIGNMENT);

        p.add(lbl);
        p.add(Box.createVerticalStrut(4));
        p.add(frm);
        p.add(exp);
        return p;
    }

    private static JPanel valBox(String label, String value) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(6, 8, 6, 8)));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(TEXT_SECOND);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        JLabel val = new JLabel(value);
        val.setFont(monoFont(14));
        val.setForeground(PRIMARY);
        val.setAlignmentX(LEFT_ALIGNMENT);
        p.add(lbl);
        p.add(val);
        return p;
    }

    private static Font monoFont(int size) {
        return new Font(Font.MONOSPACED, Font.PLAIN, size);
    }

    private static String fmt4(double v) {
        return String.format("%.4f", v);
    }

    private static void alert(String msg) {
        JOptionPane.showMessageDialog(null, msg, "MathCore", JOptionPane.WARNING_MESSAGE);
    }

    // ── entry point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(MathCoreApp::new);
    }
}
