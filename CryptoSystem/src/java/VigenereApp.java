import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

/**
 * Chiffrement de Vigenere avec interface Swing.
 * Regles de l'algorithme :
 *  - alphabet de 26 lettres (A-Z)
 *  - la casse est conservee
 *  - les accents sont retires (e accent aigu devient e)
 *  - les caracteres qui ne sont pas des lettres sont recopies tels quels
 *  - la cle n'avance que sur les lettres du message
 */
public class VigenereApp extends JFrame {

    private static final int MAX_ROWS_DETAIL = 5000;
    private static final Color BORDER_GRAY = new Color(0xC8C8C8);
    private static final Color MUTED = new Color(0x777777);
    private static final Color LINK = new Color(0x1F5FA8);
    private static final Color ERROR_COLOR = new Color(0xB00020);
    private static final Color OK_COLOR = new Color(0x333333);

    private final JTextArea inputArea = new JTextArea();
    private final JTextArea outputArea = new JTextArea();
    private final JTextField keyField = new JTextField();
    private final JToggleButton encryptBtn = new JToggleButton("Chiffrer", true);
    private final JToggleButton decryptBtn = new JToggleButton("Déchiffrer");
    private final JCheckBox liveBox = new JCheckBox("Temps réel", true);
    private final JButton runBtn = new JButton("Chiffrer", new ArrowIcon(ArrowIcon.Kind.RIGHT, 18));
    private final JButton swapBtn = new JButton("Inverser", new ArrowIcon(ArrowIcon.Kind.SWAP, 18));

    private final JLabel inputTitle = new JLabel("Message en clair");
    private final JLabel outputTitle = new JLabel("Message chiffré");
    private final JLabel inputCount = new JLabel("0 caractère");
    private final JLabel outputCount = new JLabel("0 caractère");
    private final JLabel status = new JLabel(" ");

    private final DefaultTableModel stepsModel = new DefaultTableModel(
            new String[]{"N°", "Lettre du message", "Lettre de la clé", "Décalage", "Résultat"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public VigenereApp() {
        super("Chiffrement de Vigenère");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildTabs(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        wireEvents();
        updateLabels();
        updateCounts();

        setPreferredSize(new Dimension(1040, 660));
        setMinimumSize(new Dimension(820, 520));
        pack();
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------
    // Interface
    // ------------------------------------------------------------------

    private JComponent buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER_GRAY),
                new EmptyBorder(12, 16, 12, 16)));

        JPanel keyBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        keyBox.add(new JLabel("Mot de passe"));
        keyField.setPreferredSize(new Dimension(240, 30));
        keyField.setToolTipText("Seules les lettres A à Z comptent. Les accents sont retirés.");
        keyBox.add(keyField);

        ButtonGroup group = new ButtonGroup();
        group.add(encryptBtn);
        group.add(decryptBtn);
        encryptBtn.setPreferredSize(new Dimension(110, 30));
        decryptBtn.setPreferredSize(new Dimension(110, 30));
        encryptBtn.setFocusPainted(false);
        decryptBtn.setFocusPainted(false);
        JPanel segmented = new JPanel(new GridLayout(1, 2, 0, 0));
        segmented.add(encryptBtn);
        segmented.add(decryptBtn);
        JPanel modeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        modeWrap.add(segmented);

        JPanel liveWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        liveWrap.add(liveBox);

        bar.add(keyBox, BorderLayout.WEST);
        bar.add(modeWrap, BorderLayout.CENTER);
        bar.add(liveWrap, BorderLayout.EAST);
        return bar;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBorder(new EmptyBorder(6, 0, 0, 0));
        tabs.addTab("Chiffrement", buildMainTab());
        tabs.addTab("Détail des étapes", buildStepsTab());
        tabs.addTab("Tableau de Vigenère", buildSquareTab());
        return tabs;
    }

    private JComponent buildMainTab() {
        Font mono = new Font(Font.MONOSPACED, Font.PLAIN, 15);
        for (JTextArea a : new JTextArea[]{inputArea, outputArea}) {
            a.setFont(mono);
            a.setLineWrap(true);
            a.setWrapStyleWord(true);
            a.setMargin(new Insets(8, 10, 8, 10));
        }
        outputArea.setEditable(false);
        outputArea.setBackground(new Color(0xF4F4F4));

        inputTitle.setFont(inputTitle.getFont().deriveFont(Font.BOLD, 14f));
        outputTitle.setFont(outputTitle.getFont().deriveFont(Font.BOLD, 14f));

        JButton openBtn = linkButton("Ouvrir un fichier");
        JButton clearBtn = linkButton("Effacer");
        JButton copyBtn = linkButton("Copier");
        JButton saveBtn = linkButton("Enregistrer");
        openBtn.addActionListener(e -> openFile());
        clearBtn.addActionListener(e -> clearAll());
        copyBtn.addActionListener(e -> copyResult());
        saveBtn.addActionListener(e -> saveFile());

        JPanel left = buildPane(inputTitle, inputArea, inputCount, openBtn, clearBtn);
        JPanel right = buildPane(outputTitle, outputArea, outputCount, copyBtn, saveBtn);

        runBtn.setIconTextGap(8);
        swapBtn.setIconTextGap(8);
        runBtn.setHorizontalTextPosition(SwingConstants.LEFT);
        runBtn.setPreferredSize(new Dimension(130, 36));
        swapBtn.setPreferredSize(new Dimension(130, 32));
        runBtn.setToolTipText("Applique l'algorithme (utile si le temps réel est désactivé)");
        swapBtn.setToolTipText("Met le résultat en entrée et change de mode");
        runBtn.addActionListener(e -> execute());
        swapBtn.addActionListener(e -> swap());

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints cc = new GridBagConstraints();
        cc.gridx = 0;
        cc.fill = GridBagConstraints.HORIZONTAL;
        cc.insets = new Insets(5, 0, 5, 0);
        cc.gridy = 0;
        center.add(runBtn, cc);
        cc.gridy = 1;
        center.add(swapBtn, cc);

        JPanel main = new JPanel(new GridBagLayout());
        main.setBorder(new EmptyBorder(14, 16, 8, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;

        c.gridx = 0;
        c.weightx = 1;
        main.add(left, c);

        c.gridx = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(0, 16, 0, 16);
        main.add(center, c);

        c.gridx = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 0, 0);
        main.add(right, c);
        return main;
    }

    private JPanel buildPane(JLabel title, JTextArea area, JLabel counter, JButton... actions) {
        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        for (JButton b : actions) actionBox.add(b);

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(0, 0, 8, 0));
        header.add(title, BorderLayout.WEST);
        header.add(actionBox, BorderLayout.EAST);

        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_GRAY));
        sp.setPreferredSize(new Dimension(380, 320));

        counter.setForeground(MUTED);
        counter.setBorder(new EmptyBorder(6, 2, 0, 0));

        JPanel p = new JPanel(new BorderLayout());
        p.add(header, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        p.add(counter, BorderLayout.SOUTH);
        return p;
    }

    private static JButton linkButton(String text) {
        JButton b = new JButton(text);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setForeground(LINK);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JComponent buildStepsTab() {
        JTable table = new JTable(stepsModel);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }

        JLabel hint = new JLabel("Une ligne par lettre traitée. Le décalage est la position de la lettre de la clé (A = 0, B = 1, ...).");
        hint.setForeground(MUTED);
        hint.setBorder(new EmptyBorder(0, 2, 8, 0));

        JPanel p = new JPanel(new BorderLayout());
        p.add(hint, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(14, 16, 10, 16));
        return p;
    }

    private JComponent buildSquareTab() {
        String[] cols = new String[27];
        cols[0] = "";
        for (int j = 0; j < 26; j++) {
            cols[j + 1] = String.valueOf((char) ('A' + j));
        }
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (int i = 0; i < 26; i++) {
            Object[] row = new Object[27];
            row[0] = String.valueOf((char) ('A' + i));
            for (int j = 0; j < 26; j++) {
                row[j + 1] = String.valueOf((char) ('A' + (i + j) % 26));
            }
            model.addRow(row);
        }

        JTable table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(24);
        table.setCellSelectionEnabled(true);

        final Font base = table.getFont();
        final Font bold = base.deriveFont(Font.BOLD);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, focus, r, c);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (c == 0) {
                    setFont(bold);
                    if (!sel) setBackground(new Color(0xE4E4E4));
                } else {
                    setFont(base);
                    if (!sel) setBackground(Color.WHITE);
                }
                return this;
            }
        };
        DefaultTableCellRenderer head = new DefaultTableCellRenderer();
        head.setHorizontalAlignment(SwingConstants.CENTER);
        head.setFont(bold);
        head.setBackground(new Color(0xE4E4E4));
        head.setOpaque(true);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(i == 0 ? 34 : 30);
            table.getColumnModel().getColumn(i).setCellRenderer(cell);
            table.getColumnModel().getColumn(i).setHeaderRenderer(head);
        }

        JLabel hint = new JLabel("Ligne = lettre de la clé, colonne = lettre du message, intersection = lettre chiffrée.");
        hint.setForeground(MUTED);
        hint.setBorder(new EmptyBorder(0, 2, 8, 0));

        JPanel p = new JPanel(new BorderLayout());
        p.add(hint, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(14, 16, 10, 16));
        return p;
    }

    private JComponent buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_GRAY),
                new EmptyBorder(8, 16, 8, 16)));
        bar.add(status, BorderLayout.WEST);
        return bar;
    }

    // ------------------------------------------------------------------
    // Evenements
    // ------------------------------------------------------------------

    private void wireEvents() {
        inputArea.getDocument().addDocumentListener(new SimpleDocListener(() -> {
            updateCounts();
            if (liveBox.isSelected()) execute();
        }));
        keyField.getDocument().addDocumentListener(new SimpleDocListener(() -> {
            if (liveBox.isSelected()) execute();
        }));

        encryptBtn.addActionListener(e -> { updateLabels(); execute(); });
        decryptBtn.addActionListener(e -> { updateLabels(); execute(); });
        liveBox.addActionListener(e -> { if (liveBox.isSelected()) execute(); });
        keyField.addActionListener(e -> execute());
    }

    private boolean isEncrypt() {
        return encryptBtn.isSelected();
    }

    private void updateLabels() {
        boolean enc = isEncrypt();
        runBtn.setText(enc ? "Chiffrer" : "Déchiffrer");
        inputTitle.setText(enc ? "Message en clair" : "Message chiffré");
        outputTitle.setText(enc ? "Message chiffré" : "Message en clair");
    }

    private void updateCounts() {
        inputCount.setText(countText(inputArea.getText().length()));
        outputCount.setText(countText(outputArea.getText().length()));
    }

    private static String countText(int n) {
        return n + (n > 1 ? " caractères" : " caractère");
    }

    private void execute() {
        String key = Vigenere.cleanKey(keyField.getText());
        if (key.isEmpty()) {
            outputArea.setText("");
            stepsModel.setRowCount(0);
            updateCounts();
            setStatus("Saisis un mot de passe contenant au moins une lettre (A à Z).", true);
            return;
        }

        Vigenere.Result r = Vigenere.run(inputArea.getText(), keyField.getText(), isEncrypt());
        outputArea.setText(r.text);
        outputArea.setCaretPosition(0);
        updateCounts();

        stepsModel.setRowCount(0);
        int shown = Math.min(r.steps.size(), MAX_ROWS_DETAIL);
        for (int i = 0; i < shown; i++) {
            stepsModel.addRow(r.steps.get(i));
        }

        StringBuilder msg = new StringBuilder();
        msg.append("Clé utilisée : ").append(key).append(" (").append(key.length())
           .append(key.length() > 1 ? " lettres)" : " lettre)");
        msg.append("     ").append(r.steps.size()).append(" lettre(s) traitée(s)");
        if (!key.equalsIgnoreCase(keyField.getText().trim())) {
            msg.append("     accents et caractères non alphabétiques du mot de passe ignorés");
        }
        if (r.steps.size() > MAX_ROWS_DETAIL) {
            msg.append("     détail limité aux ").append(MAX_ROWS_DETAIL).append(" premières lettres");
        }
        setStatus(msg.toString(), false);
    }

    private void setStatus(String text, boolean error) {
        status.setText(text);
        status.setForeground(error ? ERROR_COLOR : OK_COLOR);
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------

    private void swap() {
        String result = outputArea.getText();
        if (result.isEmpty()) {
            setStatus("Rien à inverser, le résultat est vide.", true);
            return;
        }
        boolean wasEncrypt = isEncrypt();
        encryptBtn.setSelected(!wasEncrypt);
        decryptBtn.setSelected(wasEncrypt);
        updateLabels();
        inputArea.setText(result);
        execute();
    }

    private void copyResult() {
        String result = outputArea.getText();
        if (result.isEmpty()) {
            setStatus("Rien à copier.", true);
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(result), null);
        setStatus("Résultat copié dans le presse-papiers.", false);
    }

    private void openFile() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Ouvrir un fichier texte");
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        try {
            String content = new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
            inputArea.setText(content);
            execute();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Lecture impossible : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveFile() {
        String result = outputArea.getText();
        if (result.isEmpty()) {
            setStatus("Rien à enregistrer.", true);
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Enregistrer le résultat");
        fc.setSelectedFile(new File(isEncrypt() ? "message_chiffre.txt" : "message_clair.txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (f.exists()) {
            int choice = JOptionPane.showConfirmDialog(this, "Le fichier existe déjà. Le remplacer ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) return;
        }
        try {
            Files.write(f.toPath(), result.getBytes(StandardCharsets.UTF_8));
            setStatus("Fichier enregistré : " + f.getName(), false);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Écriture impossible : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearAll() {
        inputArea.setText("");
        outputArea.setText("");
        stepsModel.setRowCount(0);
        updateCounts();
        setStatus(" ", false);
        inputArea.requestFocusInWindow();
    }

    // ------------------------------------------------------------------
    // Point d'entree
    // ------------------------------------------------------------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                boolean nimbus = false;
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        nimbus = true;
                        break;
                    }
                }
                if (!nimbus) {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                }
            } catch (Exception ignored) {
                // look par defaut
            }
            new VigenereApp().setVisible(true);
        });
    }

    /** Petit adaptateur pour ne pas repeter les trois methodes du DocumentListener. */
    private static final class SimpleDocListener implements DocumentListener {
        private final Runnable action;

        SimpleDocListener(Runnable action) {
            this.action = action;
        }

        @Override public void insertUpdate(DocumentEvent e) { action.run(); }
        @Override public void removeUpdate(DocumentEvent e) { action.run(); }
        @Override public void changedUpdate(DocumentEvent e) { action.run(); }
    }
}

/** Icones fleches dessinees par code (pas d'emoji, pas de fichier image). */
final class ArrowIcon implements Icon {

    enum Kind { RIGHT, SWAP }

    private final Kind kind;
    private final int size;

    ArrowIcon(Kind kind, int size) {
        this.kind = kind;
        this.size = size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(c.isEnabled() ? c.getForeground() : Color.GRAY);

        if (kind == Kind.RIGHT) {
            int cy = y + size / 2;
            drawArrow(g2, x + 1, cy, x + size - 1, cy);
        } else {
            int top = y + size / 3;
            int bottom = y + (2 * size) / 3 + 1;
            drawArrow(g2, x + 1, top, x + size - 1, top);
            drawArrow(g2, x + size - 1, bottom, x + 1, bottom);
        }
        g2.dispose();
    }

    private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2) {
        g2.drawLine(x1, y1, x2, y2);
        int dir = x2 > x1 ? -1 : 1;
        g2.drawLine(x2, y2, x2 + dir * 4, y2 - 3);
        g2.drawLine(x2, y2, x2 + dir * 4, y2 + 3);
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}

/** Moteur de l'algorithme, independant de l'interface. */
final class Vigenere {

    static final class Result {
        final String text;
        final List<Object[]> steps;

        Result(String text, List<Object[]> steps) {
            this.text = text;
            this.steps = steps;
        }
    }

    private Vigenere() {
    }

    static String stripAccents(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    static String cleanKey(String raw) {
        String n = stripAccents(raw == null ? "" : raw);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n.length(); i++) {
            char c = n.charAt(i);
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) {
                sb.append(Character.toUpperCase(c));
            }
        }
        return sb.toString();
    }

    static Result run(String text, String rawKey, boolean encrypt) {
        String key = cleanKey(rawKey);
        if (key.isEmpty()) {
            throw new IllegalArgumentException("La clé doit contenir au moins une lettre (A-Z).");
        }

        String src = stripAccents(text == null ? "" : text);
        StringBuilder out = new StringBuilder(src.length());
        List<Object[]> steps = new ArrayList<>();
        int k = 0;

        for (int i = 0; i < src.length(); i++) {
            char c = src.charAt(i);
            boolean upper = c >= 'A' && c <= 'Z';
            boolean lower = c >= 'a' && c <= 'z';

            if (!upper && !lower) {
                out.append(c);
                continue;
            }

            char base = upper ? 'A' : 'a';
            int p = c - base;
            char keyChar = key.charAt(k % key.length());
            int shift = keyChar - 'A';
            int r = encrypt ? Math.floorMod(p + shift, 26) : Math.floorMod(p - shift, 26);
            char res = (char) (base + r);

            out.append(res);
            steps.add(new Object[]{
                    steps.size() + 1,
                    String.valueOf(c),
                    String.valueOf(keyChar),
                    shift,
                    String.valueOf(res)
            });
            k++;
        }
        return new Result(out.toString(), steps);
    }
}