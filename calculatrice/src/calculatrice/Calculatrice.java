/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package calculatrice;

/**
 *
 * @author belmonde
 */
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Calculatrice rétro, un seul fichier.
 * Si ton projet utilise un package, ajoute la ligne "package monpackage;" tout en haut.
 */
public class Calculatrice extends JFrame {

    // ---------- Palette ----------
    private static final Color FOND = new Color(24, 24, 36);
    private static final Color ECRAN_FOND = new Color(155, 188, 15);
    private static final Color ECRAN_TEXTE = new Color(15, 56, 15);
    private static final Color CHIFFRE = new Color(62, 64, 102);
    private static final Color FONCTION = new Color(240, 196, 64);
    private static final Color OPERATEUR = new Color(255, 120, 60);
    private static final Color EGAL = new Color(60, 190, 120);

    private static final MathContext PRECISION = new MathContext(12, RoundingMode.HALF_UP);
    private static final int LONGUEUR_MAX = 12;        // longueur max de la saisie
    private static final int LONGUEUR_AFFICHAGE = 13;  // longueur max affichable à l'écran

    // ---------- Etat de la calculatrice ----------
    private String saisie = "0";          // ce qui est affiché
    private BigDecimal accumulateur = null; // premier opérande
    private String operateur = null;      // "+", "-", "x", "/"
    private boolean nouvelleSaisie = true; // le prochain chiffre remplace l'affichage
    private boolean erreur = false;

    private JLabel lblValeur;
    private JLabel lblExpression;

    public Calculatrice() {
        super("Calculatrice");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel racine = new JPanel(new BorderLayout(0, 18));
        racine.setBackground(FOND);
        racine.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        racine.add(creerEcran(), BorderLayout.NORTH);
        racine.add(creerClavier(), BorderLayout.CENTER);
        setContentPane(racine);

        configurerClavier();
        afficher();

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    // =====================================================================
    //  Interface
    // =====================================================================

    private JPanel creerEcran() {
        JPanel ecran = new JPanel(new BorderLayout());
        ecran.setBackground(ECRAN_FOND);
        ecran.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(8, 28, 8), 4),
                BorderFactory.createEmptyBorder(8, 12, 10, 12)));
        ecran.setPreferredSize(new Dimension(286, 92));

        lblExpression = new JLabel(" ", SwingConstants.RIGHT);
        lblExpression.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        lblExpression.setForeground(ECRAN_TEXTE);

        lblValeur = new JLabel("0", SwingConstants.RIGHT);
        lblValeur.setFont(new Font(Font.MONOSPACED, Font.BOLD, 30));
        lblValeur.setForeground(ECRAN_TEXTE);

        ecran.add(lblExpression, BorderLayout.NORTH);
        ecran.add(lblValeur, BorderLayout.CENTER);
        return ecran;
    }

    private JPanel creerClavier() {
        String[][] touches = {
            {"C", "DEL", "%", "/"},
            {"7", "8", "9", "x"},
            {"4", "5", "6", "-"},
            {"1", "2", "3", "+"},
            {"+/-", "0", ".", "="}
        };

        JPanel clavier = new JPanel(new GridLayout(5, 4, 10, 6));
        clavier.setBackground(FOND);

        for (String[] ligne : touches) {
            for (final String touche : ligne) {
                Color couleur = couleurPour(touche);
                Color texte = (couleur == FONCTION) ? FOND : Color.WHITE;
                BoutonRond bouton = new BoutonRond(libelle(touche), couleur, texte);
                bouton.addActionListener(e -> traiter(touche));
                clavier.add(bouton);
            }
        }
        return clavier;
    }

    private Color couleurPour(String touche) {
        if (touche.matches("[0-9.]")) {
            return CHIFFRE;
        }
        if (touche.equals("=")) {
            return EGAL;
        }
        if (touche.matches("[+\\-x/]")) {
            return OPERATEUR;
        }
        return FONCTION;
    }

    private String symbole(String op) {
        switch (op) {
            case "x": return "\u00D7";
            case "/": return "\u00F7";
            case "-": return "\u2212";
            default: return op;
        }
    }

    private String libelle(String touche) {
        return touche.matches("[x/\\-]") ? symbole(touche) : touche;
    }

    // Clavier physique : chiffres, opérateurs, Entrée, Retour arrière, Echap
    private void configurerClavier() {
        for (char c : "0123456789+-*/.,=%".toCharArray()) {
            String touche = (c == '*') ? "x" : (c == ',') ? "." : String.valueOf(c);
            lier(KeyStroke.getKeyStroke(c), touche);
        }
        lier(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "=");
        lier(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "DEL");
        lier(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "C");
    }

    private void lier(KeyStroke frappe, final String touche) {
        String id = "touche_" + touche;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(frappe, id);
        getRootPane().getActionMap().put(id, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                traiter(touche);
            }
        });
    }

    // =====================================================================
    //  Logique
    // =====================================================================

    private void traiter(String touche) {
        switch (touche) {
            case "C":   reinitialiser(); break;
            case "DEL": effacer(); break;
            case "%":   pourcent(); break;
            case "+/-": inverserSigne(); break;
            case "=":   egal(); break;
            case ".":   virgule(); break;
            case "+":
            case "-":
            case "x":
            case "/":   operateur(touche); break;
            default:    chiffre(touche); break;
        }
    }

    private void chiffre(String c) {
        if (erreur) {
            reinitialiser();
        }
        if (nouvelleSaisie) {
            saisie = c;
            nouvelleSaisie = false;
        } else if (saisie.equals("0")) {
            saisie = c;
        } else if (saisie.length() < LONGUEUR_MAX) {
            saisie += c;
        }
        afficher();
    }

    private void virgule() {
        if (erreur) {
            reinitialiser();
        }
        if (nouvelleSaisie) {
            saisie = "0.";
            nouvelleSaisie = false;
        } else if (!saisie.contains(".") && saisie.length() < LONGUEUR_MAX) {
            saisie += ".";
        }
        afficher();
    }

    private void operateur(String op) {
        if (erreur) {
            return;
        }
        BigDecimal courant = new BigDecimal(saisie);

        if (operateur != null && !nouvelleSaisie) {
            // enchaînement : 5 + 3 + ... calcule d'abord 5 + 3
            accumulateur = calculer(accumulateur, courant, operateur);
            if (erreur) {
                afficher();
                return;
            }
            saisie = formater(accumulateur);
        } else if (operateur == null) {
            accumulateur = courant;
        }
        // si on change d'opérateur sans rien taper, on remplace juste l'opérateur

        operateur = op;
        nouvelleSaisie = true;
        afficher();
    }

    private void egal() {
        if (erreur) {
            return;
        }
        if (operateur == null) {
            nouvelleSaisie = true; // "3 = 4" doit afficher 4, pas 34
            return;
        }
        BigDecimal resultat = calculer(accumulateur, new BigDecimal(saisie), operateur);
        operateur = null;
        accumulateur = null;
        if (!erreur) {
            saisie = formater(resultat);
            nouvelleSaisie = true;
        }
        afficher();
    }

    private BigDecimal calculer(BigDecimal a, BigDecimal b, String op) {
        BigDecimal r;
        switch (op) {
            case "+": r = a.add(b); break;
            case "-": r = a.subtract(b); break;
            case "x": r = a.multiply(b); break;
            default:
                if (b.signum() == 0) {
                    declencherErreur();
                    return BigDecimal.ZERO;
                }
                r = a.divide(b, new MathContext(15, RoundingMode.HALF_UP));
        }
        return r.round(PRECISION);
    }

    private void pourcent() {
        if (erreur) {
            return;
        }
        BigDecimal v = new BigDecimal(saisie).divide(new BigDecimal(100));
        saisie = formater(v);
        nouvelleSaisie = true;
        afficher();
    }

    private void inverserSigne() {
        if (erreur || saisie.equals("0")) {
            return;
        }
        saisie = saisie.startsWith("-") ? saisie.substring(1) : "-" + saisie;
        afficher();
    }

    private void effacer() {
        if (erreur || nouvelleSaisie) {
            return;
        }
        saisie = saisie.substring(0, saisie.length() - 1);
        if (saisie.isEmpty() || saisie.equals("-")) {
            saisie = "0";
        }
        afficher();
    }

    private void reinitialiser() {
        saisie = "0";
        accumulateur = null;
        operateur = null;
        nouvelleSaisie = true;
        erreur = false;
        afficher();
    }

    private void declencherErreur() {
        erreur = true;
        saisie = "Erreur";
        accumulateur = null;
        operateur = null;
        nouvelleSaisie = true;
    }

    // Nombre -> texte : 12 chiffres significatifs, sans zéros inutiles
    private String formater(BigDecimal v) {
        BigDecimal arrondi = v.round(PRECISION);
        if (arrondi.signum() == 0) {
            return "0";
        }
        String s = arrondi.stripTrailingZeros().toPlainString();
        if (s.length() <= LONGUEUR_AFFICHAGE) {
            return s;
        }
        // trop long : on essaie d'abord de raccourcir les décimales (1/3 -> 0.33333333333)
        for (int p = PRECISION.getPrecision() - 1; p >= 1; p--) {
            String court = arrondi.round(new MathContext(p, RoundingMode.HALF_UP))
                    .stripTrailingZeros().toPlainString();
            if (court.length() <= LONGUEUR_AFFICHAGE) {
                return court;
            }
        }
        // sinon (très grand ou très petit nombre) : notation scientifique
        return arrondi.round(new MathContext(6)).stripTrailingZeros().toString();
    }

    private void afficher() {
        lblValeur.setText(saisie);
        if (operateur != null && accumulateur != null) {
            lblExpression.setText(formater(accumulateur) + " " + symbole(operateur));
        } else {
            lblExpression.setText(" ");
        }
    }

    // =====================================================================
    //  Bouton rond dessiné par code, avec effet "touche" qui s'enfonce
    // =====================================================================

    private static class BoutonRond extends JButton {

        private final Color couleur;
        private final Color ombre;
        private boolean survol = false;

        BoutonRond(String texte, Color couleur, Color couleurTexte) {
            super(texte);
            this.couleur = couleur;
            this.ombre = couleur.darker().darker();

            setForeground(couleurTexte);
            setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false);
            setOpaque(false);
            setPreferredSize(new Dimension(64, 64));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    survol = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    survol = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int d = Math.min(getWidth(), getHeight()) - 5;
            int x = (getWidth() - d) / 2;
            int decalage = getModel().isArmed() ? 4 : 0;

            // ombre (le "socle" de la touche)
            g2.setColor(ombre);
            g2.fillOval(x, 5, d, d);

            // face de la touche
            g2.setColor(survol ? couleur.brighter() : couleur);
            g2.fillOval(x, decalage, d, d);

            // texte centré
            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (d - fm.stringWidth(getText())) / 2;
            int ty = decalage + (d - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), tx, ty);

            g2.dispose();
        }

        // le clic ne fonctionne que dans le cercle, pas dans les coins
        @Override
        public boolean contains(int x, int y) {
            int d = Math.min(getWidth(), getHeight()) - 5;
            int ox = (getWidth() - d) / 2;
            return new Ellipse2D.Float(ox, 0, d, d + 5).contains(x, y);
        }
    }

    // =====================================================================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculatrice().setVisible(true));
    }
}