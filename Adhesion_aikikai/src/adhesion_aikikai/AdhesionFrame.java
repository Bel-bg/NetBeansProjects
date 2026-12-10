package adhesion_aikikai;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Date;
import java.util.List;
import javax.persistence.EntityManager;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultFormatter;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import javax.swing.text.MaskFormatter;

/**
 * Gestion des adhésions (CRUD).
 *
 * Écran construit entièrement par le code (même charte que PratiquantsFrame) :
 * il n'y a pas de fichier .form.
 *
 * Boutons :
 *  - Enregistrer : formulaire complet et aucune ligne sélectionnée ;
 *  - Modifier / Supprimer : désactivés tant qu'aucune adhésion n'est sélectionnée
 *    dans la table (donc pendant le remplissage d'une nouvelle adhésion).
 *
 * @author belmonde
 */
public class AdhesionFrame extends JFrame {

    // ===== Charte graphique =====
    private static final Color ROUGE = new Color(0x8A1C23);
    private static final Color ROUGE_SURVOL = new Color(0x6F161C);
    private static final Color ROUGE_PRESSE = new Color(0x56111A);
    private static final Color FOND = new Color(245, 243, 240);
    private static final Color TEXTE = new Color(38, 34, 32);
    private static final Color TEXTE_DISCRET = new Color(120, 112, 106);
    private static final Color LIGNE = new Color(214, 208, 202);
    private static final Color LIGNE_CHAMP = new Color(190, 183, 176);
    private static final Color SELECTION = new Color(240, 219, 221);
    private static final Font POLICE = new Font("Noto Sans", Font.PLAIN, 13);

    private static final String STATUT_VALIDE = "Validé";
    private static final String STATUT_ATTENTE = "En attente";

    private static final DateTimeFormatter FORMAT_DATE
            = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final SimpleDateFormat affichageDate = new SimpleDateFormat("dd/MM/yyyy");

    // ===== État =====
    private Adhesion adhesionSelectionne = null;
    private boolean remplissageEnCours = false;
    private boolean enregistrementEnCours = false;

    // ===== Composants =====
    private JTextField txtId;
    private JTextField txtNumero;
    private JComboBox<Pratiquant> cmbPratiquant;
    private JFormattedTextField txtDateDebut;
    private JFormattedTextField txtDateFin;
    private JFormattedTextField txtDatePaiement;
    private JFormattedTextField txtMontant;
    private JCheckBox chkStatut;
    private Bouton btnEnregistrer;
    private Bouton btnModifier;
    private Bouton btnSupprimer;
    private JTable tblAdhesions;
    private JLabel lblNombre;

    public AdhesionFrame() {
        construireInterface();
        chargerPratiquants();
        chargerTable();
        majBoutons();

        setTitle("Gestion des Adhésions - AIKIKAI");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    // =====================================================================
    //  CONSTRUCTION DE L'INTERFACE
    // =====================================================================

    private void construireInterface() {
        creerChamps();

        PanneauCoins racine = new PanneauCoins();
        racine.setLayout(new BorderLayout());
        racine.setPreferredSize(new Dimension(1000, 600));
        racine.add(creerEnTete(), BorderLayout.NORTH);
        racine.add(creerCorps(), BorderLayout.CENTER);
        racine.add(creerPied(), BorderLayout.SOUTH);
        setContentPane(racine);

        // Les boutons dépendent de ce que l'utilisateur tape ou choisit
        DocumentListener ecouteur = new EcouteurSimple(this::majBoutons);
        txtNumero.getDocument().addDocumentListener(ecouteur);
        txtDateDebut.getDocument().addDocumentListener(ecouteur);
        txtDateFin.getDocument().addDocumentListener(ecouteur);
        txtDatePaiement.getDocument().addDocumentListener(ecouteur);
        txtMontant.getDocument().addDocumentListener(ecouteur);
        cmbPratiquant.addActionListener(e -> majBoutons());

        tblAdhesions.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                remplirFormulaire();
            }
        });

        btnEnregistrer.addActionListener(e -> sauvegarder(false));
        btnModifier.addActionListener(e -> sauvegarder(true));
        btnSupprimer.addActionListener(e -> supprimer());
    }

    private void creerChamps() {
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setFocusable(false);

        txtNumero = new JTextField();
        txtDateDebut = creerChampDate();
        txtDateFin = creerChampDate();
        txtDatePaiement = creerChampDate();
        txtMontant = new JFormattedTextField(new MontantSeulement(12));

        cmbPratiquant = new JComboBox<>();
        cmbPratiquant.setUI(new ListePlate());
        cmbPratiquant.setMaximumRowCount(8);
        cmbPratiquant.setRenderer(new RenduListe("Sélectionnez le pratiquant"));

        for (JComponent c : new JComponent[]{txtId, txtNumero, txtDateDebut, txtDateFin,
            txtDatePaiement, txtMontant, cmbPratiquant}) {
            styliser(c);
        }
        // L'identifiant est en lecture seule : on le grise
        txtId.setBackground(new Color(236, 232, 228));
        txtId.setForeground(TEXTE_DISCRET);

        chkStatut = new JCheckBox(STATUT_VALIDE);
        chkStatut.setSelected(true);
        chkStatut.setFont(POLICE);
        chkStatut.setForeground(TEXTE);
        chkStatut.setOpaque(false);
        chkStatut.setFocusPainted(false);
        chkStatut.setIconTextGap(8);
        chkStatut.setIcon(new IconeCase());
        chkStatut.setSelectedIcon(new IconeCase());
        chkStatut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chkStatut.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                chkStatut.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                chkStatut.repaint();
            }
        });

        btnEnregistrer = new Bouton("Enregistrer", Bouton.Style.PLEIN);
        btnModifier = new Bouton("Modifier", Bouton.Style.CONTOUR);
        btnSupprimer = new Bouton("Supprimer", Bouton.Style.NEUTRE);

        tblAdhesions = new JTable();
        tblAdhesions.setFont(POLICE.deriveFont(12f));
        tblAdhesions.setForeground(TEXTE);
        tblAdhesions.setRowHeight(30);
        tblAdhesions.setShowVerticalLines(false);
        tblAdhesions.setShowHorizontalLines(true);
        tblAdhesions.setGridColor(new Color(236, 232, 228));
        tblAdhesions.setIntercellSpacing(new Dimension(0, 1));
        tblAdhesions.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblAdhesions.setSelectionBackground(SELECTION);
        tblAdhesions.setSelectionForeground(TEXTE);
        tblAdhesions.setFillsViewportHeight(true);
        tblAdhesions.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblAdhesions.setDefaultRenderer(Object.class, new RenduCellule());
        tblAdhesions.getTableHeader().setDefaultRenderer(new RenduEntete());
        tblAdhesions.getTableHeader().setReorderingAllowed(false);
        tblAdhesions.getTableHeader().setPreferredSize(new Dimension(100, 34));
    }

    private JFormattedTextField creerChampDate() {
        try {
            MaskFormatter masque = new MaskFormatter("##/##/####");
            masque.setPlaceholderCharacter('_');
            JFormattedTextField champ = new JFormattedTextField(masque);
            // Une date à moitié saisie reste affichée au lieu d'être effacée à la perte du focus
            champ.setFocusLostBehavior(JFormattedTextField.PERSIST);
            return champ;
        } catch (ParseException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private JPanel creerEnTete() {
        JPanel interieur = new JPanel();
        interieur.setOpaque(false);
        interieur.setLayout(new BoxLayout(interieur, BoxLayout.Y_AXIS));
        // 76 px à gauche : le titre démarre après l'angle décoratif
        interieur.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LIGNE),
                new EmptyBorder(16, 76, 10, 0)));

        JLabel titre = new JLabel("Registre des adhésions");
        titre.setFont(POLICE.deriveFont(Font.BOLD, 22f));
        titre.setForeground(TEXTE);

        JLabel sousTitre = new JLabel("AIKIKAI DU GOLFE DU BENIN");
        sousTitre.setFont(POLICE.deriveFont(Font.BOLD, 11f));
        sousTitre.setForeground(ROUGE);

        interieur.add(titre);
        interieur.add(Box.createVerticalStrut(2));
        interieur.add(sousTitre);

        JPanel enTete = new JPanel(new BorderLayout());
        enTete.setOpaque(false);
        enTete.setBorder(new EmptyBorder(0, 44, 0, 44));
        enTete.add(interieur, BorderLayout.CENTER);
        return enTete;
    }

    private JPanel creerCorps() {
        JPanel corps = new JPanel(new BorderLayout(24, 0));
        corps.setOpaque(false);
        corps.setBorder(new EmptyBorder(24, 44, 14, 44));
        corps.add(creerFormulaire(), BorderLayout.WEST);
        corps.add(creerTable(), BorderLayout.CENTER);
        return corps;
    }

    private JPanel creerFormulaire() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);

        int ligne = 0;
        ajouterLigne(p, ligne++, "Identifiant", txtId);
        ajouterLigne(p, ligne++, "N° adhésion", txtNumero);
        ajouterLigne(p, ligne++, "Pratiquant", cmbPratiquant);
        ajouterLigne(p, ligne++, "Date début", txtDateDebut);
        ajouterLigne(p, ligne++, "Date fin", txtDateFin);
        ajouterLigne(p, ligne++, "Date paiement", txtDatePaiement);
        ajouterLigne(p, ligne++, "Montant", txtMontant);
        ajouterLigne(p, ligne++, "Statut", chkStatut);

        JPanel boutons = new JPanel(new GridLayout(1, 3, 10, 0));
        boutons.setOpaque(false);
        boutons.add(btnEnregistrer);
        boutons.add(btnModifier);
        boutons.add(btnSupprimer);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = ligne++;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(8, 0, 0, 0);
        p.add(boutons, c);

        // Pousse le tout vers le haut
        GridBagConstraints reste = new GridBagConstraints();
        reste.gridx = 0;
        reste.gridy = ligne;
        reste.weighty = 1;
        p.add(Box.createGlue(), reste);
        return p;
    }

    private void ajouterLigne(JPanel p, int ligne, String texte, JComponent champ) {
        JLabel libelle = new JLabel(texte);
        libelle.setFont(POLICE.deriveFont(12f));
        libelle.setForeground(TEXTE);
        libelle.setPreferredSize(new Dimension(110, 30));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = ligne;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 10, 0);
        p.add(libelle, c);

        champ.setPreferredSize(new Dimension(250, 30));
        c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = ligne;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);
        p.add(champ, c);
    }

    private JScrollPane creerTable() {
        JScrollPane defilement = new JScrollPane(tblAdhesions);
        defilement.setBorder(BorderFactory.createLineBorder(LIGNE_CHAMP));
        defilement.getViewport().setBackground(Color.WHITE);
        return defilement;
    }

    private JPanel creerPied() {
        lblNombre = new JLabel(" ");
        lblNombre.setFont(POLICE.deriveFont(12f));
        lblNombre.setForeground(TEXTE_DISCRET);
        lblNombre.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel pied = new JPanel(new BorderLayout());
        pied.setOpaque(false);
        pied.setBorder(new EmptyBorder(0, 44, 0, 70));
        pied.setPreferredSize(new Dimension(10, 72));
        pied.add(lblNombre, BorderLayout.EAST);
        return pied;
    }

    /** Applique la charte : fond blanc, bordure grise, bordure rouge au focus, curseur rouge. */
    private void styliser(final JComponent c) {
        c.setFont(POLICE);
        c.setForeground(TEXTE);
        c.setBackground(Color.WHITE);
        c.setBorder(new BordureChamp(c instanceof JComboBox ? 2 : 10));
        if (c instanceof JTextComponent) {
            JTextComponent t = (JTextComponent) c;
            t.setCaretColor(ROUGE);
            t.setSelectionColor(SELECTION);
            t.setSelectedTextColor(TEXTE);
        }
        c.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                c.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                c.repaint();
            }
        });
    }

    // =====================================================================
    //  DONNÉES
    // =====================================================================

    private void chargerPratiquants() {
        EntityManager em = JpaUtil.em();
        try {
            List<Pratiquant> pratiquants = em.createNamedQuery("Pratiquant.findAll", Pratiquant.class).getResultList();
            DefaultComboBoxModel<Pratiquant> modele = new DefaultComboBoxModel<>();
            modele.addElement(null); // ligne "Sélectionnez le pratiquant"
            for (Pratiquant p : pratiquants) {
                modele.addElement(p);
            }
            cmbPratiquant.setModel(modele);
            cmbPratiquant.setSelectedIndex(0);
        } finally {
            em.close();
        }
    }

    private void chargerTable() {
        EntityManager em = JpaUtil.em();
        try {
            List<Adhesion> liste = em.createNamedQuery("Adhesion.findAll", Adhesion.class).getResultList();

            DefaultTableModel modele = new DefaultTableModel(new Object[]{
                "Identifiant", "N° Adhésion", "Pratiquant", "Montant", "Statut"}, 0) {
                @Override
                public boolean isCellEditable(int ligne, int colonne) {
                    return false;
                }
            };
            for (Adhesion a : liste) {
                String nomPratiquant = a.getIdPratiquant() != null
                        ? a.getIdPratiquant().getNom() + " " + a.getIdPratiquant().getPrenom() : "";
                modele.addRow(new Object[]{
                    a.getIdAdhesion(),
                    a.getNumeroAdhesion(),
                    nomPratiquant,
                    a.getMontant(),
                    a.getStatut()
                });
            }
            tblAdhesions.setModel(modele);
            ajusterColonnes();
            lblNombre.setText(liste.size() + (liste.size() > 1 ? " adhésions" : " adhésion"));
        } finally {
            em.close();
        }
    }

    private void ajusterColonnes() {
        TableColumnModel m = tblAdhesions.getColumnModel();
        int[] largeurs = {80, 110, 200, 80, 90};
        for (int i = 0; i < largeurs.length && i < m.getColumnCount(); i++) {
            m.getColumn(i).setPreferredWidth(largeurs[i]);
        }
    }

    /** Clic sur une ligne : le formulaire se remplit tout seul. */
    private void remplirFormulaire() {
        int ligne = tblAdhesions.getSelectedRow();
        if (ligne < 0) {
            return;
        }
        Integer id = (Integer) tblAdhesions.getValueAt(ligne, 0);
        EntityManager em = JpaUtil.em();
        remplissageEnCours = true;
        try {
            Adhesion a = em.find(Adhesion.class, id);
            if (a == null) {
                return;
            }
            adhesionSelectionne = a;
            txtId.setText(String.valueOf(a.getIdAdhesion()));
            txtNumero.setText(a.getNumeroAdhesion());
            cmbPratiquant.setSelectedItem(a.getIdPratiquant());
            definirDate(txtDateDebut, a.getDateDebut());
            definirDate(txtDateFin, a.getDateFin());
            definirDate(txtDatePaiement, a.getDatePaiement());
            txtMontant.setText(a.getMontant() != null ? a.getMontant().toPlainString() : "");
            chkStatut.setSelected(STATUT_VALIDE.equals(a.getStatut()));
        } finally {
            em.close();
            remplissageEnCours = false;
            majBoutons();
        }
    }

    private void definirDate(JFormattedTextField champ, Date date) {
        if (date != null) {
            champ.setText(affichageDate.format(date));
        } else {
            champ.setValue(null);
        }
    }

    private void viderFormulaire() {
        remplissageEnCours = true;
        adhesionSelectionne = null;
        txtId.setText("");
        txtNumero.setText("");
        txtDateDebut.setValue(null);
        txtDateFin.setValue(null);
        txtDatePaiement.setValue(null);
        txtMontant.setText("");
        chkStatut.setSelected(true);
        cmbPratiquant.setSelectedIndex(0);
        tblAdhesions.clearSelection();
        remplissageEnCours = false;
        majBoutons();
    }

    // =====================================================================
    //  ÉTAT DES BOUTONS
    // =====================================================================

    /**
     * Tous désactivés par défaut.
     * Enregistrer : formulaire complet, aucune ligne sélectionnée (sinon on créerait un doublon),
     *               aucun enregistrement en cours.
     * Modifier    : formulaire complet et une ligne sélectionnée.
     * Supprimer   : une ligne sélectionnée.
     * Pendant le remplissage d'une nouvelle adhésion, Modifier et Supprimer restent donc grisés.
     */
    private void majBoutons() {
        if (remplissageEnCours) {
            return;
        }
        boolean complet = champsRenseignes();
        boolean ligneSelectionnee = adhesionSelectionne != null;
        btnEnregistrer.setEnabled(complet && !ligneSelectionnee && !enregistrementEnCours);
        btnModifier.setEnabled(complet && ligneSelectionnee && !enregistrementEnCours);
        btnSupprimer.setEnabled(ligneSelectionnee && !enregistrementEnCours);
    }

    private boolean champsRenseignes() {
        String paiement = txtDatePaiement.getText();
        boolean paiementOk = estVide(paiement) || estComplete(paiement); // date de paiement facultative
        return !txtNumero.getText().trim().isEmpty()
                && !txtMontant.getText().trim().isEmpty()
                && estComplete(txtDateDebut.getText())
                && estComplete(txtDateFin.getText())
                && paiementOk
                && cmbPratiquant.getSelectedItem() != null;
    }

    private static boolean estComplete(String date) {
        return date.length() == 10 && !date.contains("_");
    }

    private static boolean estVide(String date) {
        return date.replaceAll("[_/\\s]", "").isEmpty();
    }

    // =====================================================================
    //  ENREGISTRER / MODIFIER / SUPPRIMER
    // =====================================================================

    private void sauvegarder(boolean modification) {
        if (modification && adhesionSelectionne == null) {
            erreur("Sélectionnez d'abord une adhésion dans la table.");
            return;
        }
        BigDecimal montant;
        try {
            montant = new BigDecimal(txtMontant.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            erreur("Le montant saisi n'est pas valide.");
            return;
        }
        Date dateDebut = lireDate(txtDateDebut, "Date début");
        if (dateDebut == null) {
            return;
        }
        Date dateFin = lireDate(txtDateFin, "Date fin");
        if (dateFin == null) {
            return;
        }
        Date datePaiement = null;
        if (!estVide(txtDatePaiement.getText())) {
            datePaiement = lireDate(txtDatePaiement, "Date paiement");
            if (datePaiement == null) {
                return;
            }
        }
        String numero = txtNumero.getText().trim();
        Pratiquant choisi = (Pratiquant) cmbPratiquant.getSelectedItem();

        enregistrementEnCours = true;
        majBoutons();

        EntityManager em = JpaUtil.em();
        boolean reussi = false;
        try {
            em.getTransaction().begin();
            Adhesion a = modification
                    ? em.find(Adhesion.class, adhesionSelectionne.getIdAdhesion())
                    : new Adhesion();
            a.setNumeroAdhesion(numero);
            a.setDateDebut(dateDebut);
            a.setDateFin(dateFin);
            a.setDatePaiement(datePaiement);
            a.setMontant(montant);
            a.setStatut(chkStatut.isSelected() ? STATUT_VALIDE : STATUT_ATTENTE);
            // Pratiquant rattaché à l'EntityManager courant
            a.setIdPratiquant(em.find(Pratiquant.class, choisi.getIdPratiquant()));
            if (!modification) {
                em.persist(a);
            }
            em.getTransaction().commit();
            reussi = true;
        } catch (Exception ex) {
            annuler(em);
            erreur((modification ? "La modification a échoué : " : "L'enregistrement a échoué : ") + ex.getMessage());
        } finally {
            em.close();
            enregistrementEnCours = false;
            majBoutons();
        }

        if (reussi) {
            viderFormulaire();
            chargerTable();
            info(modification ? "Adhésion modifiée avec succès." : "Adhésion enregistrée avec succès.");
        }
    }

    private void supprimer() {
        if (adhesionSelectionne == null) {
            erreur("Sélectionnez une adhésion à supprimer.");
            return;
        }
        int choix = JOptionPane.showConfirmDialog(fenetre(), "Supprimer cette adhésion définitivement ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) {
            return;
        }
        EntityManager em = JpaUtil.em();
        boolean reussi = false;
        try {
            em.getTransaction().begin();
            em.remove(em.find(Adhesion.class, adhesionSelectionne.getIdAdhesion()));
            em.getTransaction().commit();
            reussi = true;
        } catch (Exception ex) {
            annuler(em);
            erreur("Suppression impossible : " + ex.getMessage());
        } finally {
            em.close();
        }
        if (reussi) {
            viderFormulaire();
            chargerTable();
            info("Adhésion supprimée.");
        }
    }

    private void annuler(EntityManager em) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
    }

    private Date lireDate(JFormattedTextField champ, String nom) {
        try {
            LocalDate date = LocalDate.parse(champ.getText().trim(), FORMAT_DATE);
            return java.sql.Date.valueOf(date);
        } catch (DateTimeException ex) {
            erreur(nom + " invalide. Format attendu : jj/mm/aaaa.");
            return null;
        }
    }

    // =====================================================================
    //  MESSAGES
    // =====================================================================

    /** Fenêtre qui porte l'écran : la principale quand il y est intégré. */
    private Window fenetre() {
        Window w = SwingUtilities.getWindowAncestor(getContentPane());
        return w != null ? w : this;
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(fenetre(), message, "Adhésions", JOptionPane.INFORMATION_MESSAGE);
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(fenetre(), message, "Adhésions", JOptionPane.ERROR_MESSAGE);
    }

    // =====================================================================
    //  COMPOSANTS GRAPHIQUES
    // =====================================================================

    /** Fond uni avec les quatre angles décoratifs. */
    private static final class PanneauCoins extends JPanel {

        private final Image hautGauche = charger("/ressources/haut_gauche.png");
        private final Image hautDroit = charger("/ressources/haut_droit.png");
        private final Image basGauche = charger("/ressources/bas_gauche.png");
        private final Image basDroit = charger("/ressources/bas_droit.png");

        PanneauCoins() {
            setBackground(FOND);
        }

        private static Image charger(String chemin) {
            java.net.URL url = AdhesionFrame.class.getResource(chemin);
            return url != null ? new ImageIcon(url).getImage() : null;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int w = getWidth();
            int h = getHeight();
            dessiner(g, hautGauche, 0, 0, false, false);
            dessiner(g, hautDroit, w, 0, true, false);
            dessiner(g, basGauche, 0, h, false, true);
            dessiner(g, basDroit, w, h, true, true);
        }

        private void dessiner(Graphics g, Image image, int x, int y, boolean droite, boolean bas) {
            if (image == null) {
                return;
            }
            int largeur = image.getWidth(null);
            int hauteur = image.getHeight(null);
            g.drawImage(image, droite ? x - largeur : x, bas ? y - hauteur : y, this);
        }
    }

    /** Bouton plat aux couleurs du club, avec un état désactivé bien visible. */
    private static final class Bouton extends JButton {

        enum Style { PLEIN, CONTOUR, NEUTRE }

        private final Style style;

        Bouton(String texte, Style style) {
            super(texte);
            this.style = style;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setFont(POLICE.deriveFont(Font.BOLD, 12f));
            setPreferredSize(new Dimension(100, 36));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public void setEnabled(boolean actif) {
            super.setEnabled(actif);
            setCursor(Cursor.getPredefinedCursor(actif ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            Color fond;
            Color texte;
            Color bordure = null;
            boolean presse = getModel().isPressed();
            boolean survol = getModel().isRollover();
            if (!isEnabled()) {
                fond = new Color(232, 228, 224);
                texte = new Color(160, 154, 148);
            } else if (style == Style.PLEIN) {
                fond = presse ? ROUGE_PRESSE : survol ? ROUGE_SURVOL : ROUGE;
                texte = Color.WHITE;
            } else if (style == Style.CONTOUR) {
                fond = presse ? new Color(232, 200, 203) : survol ? new Color(246, 232, 233) : Color.WHITE;
                texte = ROUGE;
                bordure = ROUGE;
            } else {
                fond = (presse || survol) ? TEXTE : Color.WHITE;
                texte = (presse || survol) ? Color.WHITE : TEXTE;
                bordure = TEXTE;
            }

            g2.setColor(fond);
            g2.fillRect(2, 2, w - 4, h - 4);
            if (bordure != null) {
                g2.setColor(bordure);
                g2.drawRect(2, 2, w - 5, h - 5);
            }
            if (isEnabled() && isFocusOwner()) {
                g2.setColor(new Color(138, 28, 35, 110));
                g2.setStroke(new BasicStroke(2f));
                g2.drawRect(1, 1, w - 3, h - 3);
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (w - fm.stringWidth(getText())) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(texte);
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    /** Case à cocher plate : carré blanc au repos, carré rouge avec coche blanche quand elle est cochée. */
    private static final class IconeCase implements Icon {

        private static final int TAILLE = 16;

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean coche = c instanceof AbstractButton && ((AbstractButton) c).isSelected();

            g2.setColor(coche ? ROUGE : Color.WHITE);
            g2.fillRect(x, y, TAILLE, TAILLE);
            if (c.hasFocus()) {
                g2.setColor(ROUGE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRect(x + 1, y + 1, TAILLE - 3, TAILLE - 3);
            } else {
                g2.setColor(coche ? ROUGE : LIGNE_CHAMP);
                g2.drawRect(x, y, TAILLE - 1, TAILLE - 1);
            }
            if (coche) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x + 4, y + 8, x + 7, y + 11);
                g2.drawLine(x + 7, y + 11, x + 12, y + 5);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return TAILLE;
        }

        @Override
        public int getIconHeight() {
            return TAILLE;
        }
    }

    /** Bordure grise au repos, rouge de 2 px quand le champ a le focus. */
    private static final class BordureChamp extends AbstractBorder {

        private final int cote;

        /** @param cote marge intérieure gauche et droite (petite pour une liste, dont le bouton doit toucher le bord) */
        BordureChamp(int cote) {
            this.cote = cote;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            if (c.isEnabled() && c.hasFocus()) {
                g2.setColor(ROUGE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRect(x + 1, y + 1, w - 3, h - 3);
            } else {
                g2.setColor(LIGNE_CHAMP);
                g2.drawRect(x, y, w - 1, h - 1);
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(cote == 10 ? 4 : 2, cote, cote == 10 ? 4 : 2, cote);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(cote == 10 ? 4 : 2, cote, cote == 10 ? 4 : 2, cote);
            return insets;
        }
    }

    /**
     * Liste déroulante au dessin maîtrisé : fond blanc, flèche rouge, pas de bleu de sélection.
     * Elle donne le même résultat quel que soit le look and feel installé.
     */
    private static final class ListePlate extends BasicComboBoxUI {

        @Override
        protected JButton createArrowButton() {
            JButton bouton = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Color.WHITE);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.setColor(ROUGE);
                    g2.fillPolygon(new int[]{cx - 4, cx + 4, cx}, new int[]{cy - 2, cy - 2, cy + 3}, 3);
                    g2.dispose();
                }
            };
            bouton.setBorder(BorderFactory.createEmptyBorder());
            bouton.setContentAreaFilled(false);
            bouton.setFocusable(false);
            bouton.setPreferredSize(new Dimension(26, 26));
            return bouton;
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(BorderFactory.createLineBorder(ROUGE));
            return popup;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle zone, boolean focus) {
            g.setColor(comboBox.getBackground());
            g.fillRect(zone.x, zone.y, zone.width, zone.height);
        }

        @Override
        @SuppressWarnings("unchecked")
        public void paintCurrentValue(Graphics g, Rectangle zone, boolean focus) {
            ListCellRenderer<Object> rendu = (ListCellRenderer<Object>) comboBox.getRenderer();
            Component c = rendu.getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
            c.setFont(comboBox.getFont());
            currentValuePane.paintComponent(g, c, comboBox, zone.x, zone.y, zone.width, zone.height, false);
        }
    }

    /** Rendu de la liste des pratiquants : « Nom Prénom (licence) », ligne vide libellée, sélection rouge pâle. */
    private static final class RenduListe extends DefaultListCellRenderer {

        private final String libelleVide;

        RenduListe(String libelleVide) {
            this.libelleVide = libelleVide;
        }

        @Override
        public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index,
                boolean selectionne, boolean focus) {
            super.getListCellRendererComponent(liste, valeur, index, selectionne, focus);
            if (valeur == null) {
                setText(libelleVide);
                setForeground(TEXTE_DISCRET);
            } else if (valeur instanceof Pratiquant) {
                Pratiquant p = (Pratiquant) valeur;
                setText(p.getNom() + " " + p.getPrenom() + " (" + p.getNumeroLicence() + ")");
                setForeground(TEXTE);
            } else {
                setForeground(TEXTE);
            }
            setBackground(selectionne ? SELECTION : Color.WHITE);
            setBorder(new EmptyBorder(3, 8, 3, 8));
            return this;
        }
    }

    private static final class RenduCellule extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selectionne,
                boolean focus, int ligne, int colonne) {
            super.getTableCellRendererComponent(table, valeur, selectionne, false, ligne, colonne);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            setForeground(TEXTE);
            setBackground(selectionne ? SELECTION : (ligne % 2 == 0 ? Color.WHITE : new Color(250, 248, 246)));
            return this;
        }
    }

    private static final class RenduEntete extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selectionne,
                boolean focus, int ligne, int colonne) {
            super.getTableCellRendererComponent(table, valeur, false, false, ligne, colonne);
            setOpaque(true);
            setBackground(ROUGE);
            setForeground(Color.WHITE);
            setFont(POLICE.deriveFont(Font.BOLD, 12f));
            setBorder(new EmptyBorder(0, 8, 0, 8));
            setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }
    }

    /** Écouteur de document qui réagit aux trois types de modification. */
    private static final class EcouteurSimple implements DocumentListener {

        private final Runnable action;

        EcouteurSimple(Runnable action) {
            this.action = action;
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            action.run();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            action.run();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            action.run();
        }
    }

    /** Format du montant : chiffres et un séparateur décimal (point ou virgule), longueur maximale limitée. */
    private static final class MontantSeulement extends DefaultFormatter {

        private final int max;

        MontantSeulement(int max) {
            this.max = max;
            setOverwriteMode(false);
        }

        @Override
        protected DocumentFilter getDocumentFilter() {
            return new DocumentFilter() {
                @Override
                public void insertString(FilterBypass fb, int offset, String texte, AttributeSet attrs)
                        throws BadLocationException {
                    replace(fb, offset, 0, texte, attrs);
                }

                @Override
                public void replace(FilterBypass fb, int offset, int longueur, String texte, AttributeSet attrs)
                        throws BadLocationException {
                    String propre = texte == null ? "" : texte.replaceAll("[^0-9.,]", "");
                    // un seul séparateur décimal dans le champ
                    String actuel = fb.getDocument().getText(0, fb.getDocument().getLength());
                    String reste = actuel.substring(0, offset) + actuel.substring(offset + longueur);
                    if (reste.contains(".") || reste.contains(",")) {
                        propre = propre.replaceAll("[.,]", "");
                    } else {
                        boolean vu = false;
                        StringBuilder sb = new StringBuilder();
                        for (char ch : propre.toCharArray()) {
                            if (ch == '.' || ch == ',') {
                                if (vu) {
                                    continue;
                                }
                                vu = true;
                            }
                            sb.append(ch);
                        }
                        propre = sb.toString();
                    }
                    int place = max - (fb.getDocument().getLength() - longueur);
                    if (propre.length() > place) {
                        propre = propre.substring(0, Math.max(place, 0));
                    }
                    super.replace(fb, offset, longueur, propre, attrs);
                }
            };
        }
    }
}
