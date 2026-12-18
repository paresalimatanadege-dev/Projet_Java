// Nom1 Prenom1, Nom2 Prenom2
package front;

import back.EtudiantDAO;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

/** Interface 2 : saisir un nouvel étudiant (avec son mot de passe). */
public class FormEtudiant extends JFrame {
    private static final int LONGUEUR_MIN = 4;

    private final JTextField champNom = new JTextField(18);
    private final JTextField champPrenom = new JTextField(18);
    private final JPasswordField champMdp = new JPasswordField(18);
    private final JPasswordField champConfirmation = new JPasswordField(18);
    private final EtudiantDAO dao = new EtudiantDAO();

    public FormEtudiant() {
        super("Nouvel étudiant");
        JPanel p = new JPanel(new GridLayout(5, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        p.add(new JLabel("Nom :"));                    p.add(champNom);
        p.add(new JLabel("Prénom :"));                 p.add(champPrenom);
        p.add(new JLabel("Mot de passe :"));           p.add(champMdp);
        p.add(new JLabel("Confirmer le mot de passe :")); p.add(champConfirmation);

        JButton valider = new JButton("Enregistrer");
        valider.addActionListener(e -> enregistrer());
        p.add(new JLabel());                           p.add(valider);

        setContentPane(p);
        pack();
        setLocationRelativeTo(null);
    }

    private void enregistrer() {
        String nom = champNom.getText().trim();
        String prenom = champPrenom.getText().trim();
        char[] mdp = champMdp.getPassword();
        char[] confirmation = champConfirmation.getPassword();
        try {
            if (nom.isEmpty() || prenom.isEmpty() || mdp.length == 0) {
                avertir("Renseignez le nom, le prénom et le mot de passe.");
                return;
            }
            if (mdp.length < LONGUEUR_MIN) {
                avertir("Le mot de passe doit contenir au moins " + LONGUEUR_MIN + " caractères.");
                return;
            }
            if (!Arrays.equals(mdp, confirmation)) {
                avertir("Les deux mots de passe ne sont pas identiques.");
                return;
            }
            dao.ajouter(nom, prenom, new String(mdp));
            JOptionPane.showMessageDialog(this, "Étudiant enregistré : " + prenom + " " + nom);
            champNom.setText("");
            champPrenom.setText("");
            champMdp.setText("");
            champConfirmation.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur base de données : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(mdp, ' ');
            Arrays.fill(confirmation, ' ');
        }
    }

    private void avertir(String message) {
        JOptionPane.showMessageDialog(this, message, "Champs invalides", JOptionPane.WARNING_MESSAGE);
    }
}
