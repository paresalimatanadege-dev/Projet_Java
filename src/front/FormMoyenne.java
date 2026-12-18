// Nom1 Prenom1, Nom2 Prenom2
package front;

import back.*;
import modele.Item;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Arrays;
import java.util.Locale;

/** Interface 4 : un étudiant s'identifie, puis consulte sa moyenne et ses notes. */
public class FormMoyenne extends JFrame {
    private static final int MAX_TENTATIVES = 3;

    private final JComboBox<Item> listeEtudiants = new JComboBox<>();
    private final JPasswordField champMdp = new JPasswordField(12);
    private final JButton voir = new JButton("Se connecter et voir ma moyenne");
    private final JLabel resultat = new JLabel(" ");
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Exercice", "Votre réponse", "Note", "Date"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final ReponseDAO reponseDAO = new ReponseDAO();
    private int tentatives = 0;

    public FormMoyenne() {
        super("Ma moyenne");
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        haut.add(new JLabel("Étudiant :"));
        haut.add(listeEtudiants);
        haut.add(new JLabel("Mot de passe :"));
        haut.add(champMdp);
        voir.addActionListener(e -> afficher());
        champMdp.addActionListener(e -> afficher());   // touche Entrée
        haut.add(voir);

        resultat.setFont(resultat.getFont().deriveFont(Font.BOLD, 16f));
        resultat.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        JTable table = new JTable(modele);
        table.getColumnModel().getColumn(0).setPreferredWidth(300);

        setLayout(new BorderLayout());
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(resultat, BorderLayout.SOUTH);

        // changer d'étudiant efface les données affichées
        listeEtudiants.addActionListener(e -> effacer());

        try {
            for (Item i : etudiantDAO.lister()) listeEtudiants.addItem(i);
        } catch (Exception ex) {
            erreur(ex);
        }
        setSize(950, 380);
        setLocationRelativeTo(null);
    }

    private void effacer() {
        modele.setRowCount(0);
        resultat.setText(" ");
        champMdp.setText("");
    }

    private void afficher() {
        Item etu = (Item) listeEtudiants.getSelectedItem();
        if (etu == null || !voir.isEnabled()) return;

        char[] saisie = champMdp.getPassword();
        String mdp = new String(saisie);
        Arrays.fill(saisie, ' ');
        champMdp.setText("");
        if (mdp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Saisissez votre mot de passe.");
            return;
        }
        try {
            if (!etudiantDAO.verifier(etu.id, mdp)) {
                modele.setRowCount(0);
                resultat.setText(" ");
                tentatives++;
                if (tentatives >= MAX_TENTATIVES) {
                    voir.setEnabled(false);
                    champMdp.setEnabled(false);
                    JOptionPane.showMessageDialog(this,
                            "Trop de tentatives. Fermez cette fenêtre puis rouvrez-la pour réessayer.",
                            "Accès bloqué", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Mot de passe incorrect. Tentatives restantes : " + (MAX_TENTATIVES - tentatives),
                            "Accès refusé", JOptionPane.WARNING_MESSAGE);
                }
                return;
            }
            tentatives = 0;
            modele.setRowCount(0);
            for (String[] ligne : reponseDAO.details(etu.id)) modele.addRow(ligne);
            Double m = etudiantDAO.moyenne(etu.id);
            resultat.setText(m == null
                    ? etu.libelle + " : aucune note pour le moment."
                    : String.format(Locale.FRANCE, "Moyenne de %s : %.2f / 20", etu.libelle, m));
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    private void erreur(Exception ex) {
        JOptionPane.showMessageDialog(this, "Erreur base de données : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
