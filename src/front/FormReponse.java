// Nom1 Prenom1, Nom2 Prenom2
package front;

import back.*;
import modele.Item;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Arrays;

/** Interface 3 : un étudiant propose une réponse à un exercice. */
public class FormReponse extends JFrame {
    private final JComboBox<Item> listeEtudiants = new JComboBox<>();
    private final JComboBox<Item> listeExercices = new JComboBox<>();
    private final JTextArea enonce = new JTextArea(3, 30);
    private final JTextField reponse = new JTextField(20);
    private final JPasswordField champMdp = new JPasswordField(20);
    private int tentatives = 0;
    private static final int MAX_TENTATIVES = 3;

    private final EtudiantDAO etudiantDAO = new EtudiantDAO();
    private final ExerciceDAO exerciceDAO = new ExerciceDAO();
    private final ReponseDAO reponseDAO = new ReponseDAO();

    public FormReponse() {
        super("Proposer une réponse");
        enonce.setEditable(false);
        enonce.setLineWrap(true);
        enonce.setWrapStyleWord(true);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.fill = GridBagConstraints.HORIZONTAL;

        ajouter(p, g, 0, "Étudiant :", listeEtudiants);
        ajouter(p, g, 1, "Mot de passe :", champMdp);
        ajouter(p, g, 2, "Exercice :", listeExercices);
        ajouter(p, g, 3, "Énoncé :", new JScrollPane(enonce));
        ajouter(p, g, 4, "Votre réponse :", reponse);

        JButton envoyer = new JButton("Envoyer la réponse");
        envoyer.addActionListener(e -> envoyer());
        g.gridx = 1; g.gridy = 5;
        p.add(envoyer, g);

        listeExercices.addActionListener(e -> afficherEnonce());
        charger();

        setContentPane(p);
        pack();
        setLocationRelativeTo(null);
    }

    private void ajouter(JPanel p, GridBagConstraints g, int ligne, String texte, JComponent c) {
        g.gridx = 0; g.gridy = ligne; g.weightx = 0;
        p.add(new JLabel(texte), g);
        g.gridx = 1; g.weightx = 1;
        p.add(c, g);
    }

    private void charger() {
        try {
            listeEtudiants.removeAllItems();
            listeExercices.removeAllItems();
            for (Item i : etudiantDAO.lister()) listeEtudiants.addItem(i);
            for (Item i : exerciceDAO.lister()) listeExercices.addItem(i);
            afficherEnonce();
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    private void afficherEnonce() {
        Item exo = (Item) listeExercices.getSelectedItem();
        enonce.setText(exo == null ? "" : exo.detail);
    }

    private void envoyer() {
        Item etu = (Item) listeEtudiants.getSelectedItem();
        Item exo = (Item) listeExercices.getSelectedItem();
        String texte = reponse.getText().trim();
        if (etu == null || exo == null) {
            JOptionPane.showMessageDialog(this, "Choisissez un étudiant et un exercice.");
            return;
        }
        if (texte.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Saisissez votre réponse.");
            return;
        }
        if (tentatives >= MAX_TENTATIVES) {
            JOptionPane.showMessageDialog(this,
                    "Trop de tentatives. Fermez cette fenêtre puis rouvrez-la pour réessayer.",
                    "Accès bloqué", JOptionPane.ERROR_MESSAGE);
            return;
        }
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
                tentatives++;
                JOptionPane.showMessageDialog(this,
                        "Mot de passe incorrect. Tentatives restantes : "
                                + Math.max(0, MAX_TENTATIVES - tentatives),
                        "Accès refusé", JOptionPane.WARNING_MESSAGE);
                return;
            }
            tentatives = 0;
            if (reponseDAO.dejaRepondu(etu.id, exo.id)) {
                JOptionPane.showMessageDialog(this,
                        etu.libelle + " a déjà répondu à cet exercice. Une seule soumission est autorisée.",
                        "Déjà soumis", JOptionPane.WARNING_MESSAGE);
                return;
            }
            double note = reponseDAO.soumettre(etu.id, exo.id, texte);
            JOptionPane.showMessageDialog(this, note > 0
                    ? "Bonne réponse ! Note : " + note + " / 20"
                    : "Réponse incorrecte. Note : 0 / 20");
            reponse.setText("");
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Réponse déjà enregistrée pour cet exercice.",
                    "Déjà soumis", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            erreur(ex);
        }
    }

    private void erreur(Exception ex) {
        JOptionPane.showMessageDialog(this, "Erreur base de données : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
