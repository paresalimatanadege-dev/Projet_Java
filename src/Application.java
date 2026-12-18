// Nom1 Prenom1, Nom2 Prenom2
import front.FormEtudiant;
import front.FormMoyenne;
import front.FormReponse;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Application {

    static final Color BLEU = new Color(0x1d3557);
    static final Color BLEU_SURVOL = new Color(0x2f5d8a);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Système d'évaluations en ligne");
            f.setContentPane(contenu());
            f.setSize(900, 520);
            f.setMinimumSize(new Dimension(860, 420));
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    /** Page : titre en haut, les trois menus centrés, fond blanc. */
    static JPanel contenu() {
        JPanel racine = new JPanel(new BorderLayout());
        racine.setBackground(Color.WHITE);

        // Titre en haut, séparé du reste par un filet
        JLabel titre = new JLabel("Évaluations en ligne", SwingConstants.CENTER);
        titre.setFont(new Font("Segoe UI", Font.BOLD, 34));
        titre.setForeground(BLEU);
        titre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, BLEU),
                BorderFactory.createEmptyBorder(28, 0, 22, 0)));
        racine.add(titre, BorderLayout.NORTH);

        // Les trois menus, centrés au milieu de la page
        JPanel menus = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        menus.setOpaque(false);
        menus.add(new Bouton("Nouvel étudiant", () -> new FormEtudiant().setVisible(true)));
        menus.add(new Bouton("Proposer une réponse", () -> new FormReponse().setVisible(true)));
        menus.add(new Bouton("Voir ma moyenne", () -> new FormMoyenne().setVisible(true)));

        JPanel centre = new JPanel(new GridBagLayout());   // centre horizontalement et verticalement
        centre.setOpaque(false);
        centre.add(menus);
        racine.add(centre, BorderLayout.CENTER);
        return racine;
    }

    /** Bouton plat, sobre, de taille identique pour les trois menus. */
    static class Bouton extends JButton {
        private boolean survol = false;

        Bouton(String texte, Runnable action) {
            super(texte);
            setPreferredSize(new Dimension(250, 56));
            setFont(new Font("Segoe UI", Font.BOLD, 16));
            setMargin(new Insets(0, 6, 0, 6));
            setForeground(Color.WHITE);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> action.run());
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { survol = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { survol = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(survol ? BLEU_SURVOL : BLEU);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);   // dessine le texte
        }
    }
}