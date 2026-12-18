// TRAORE Inoussa, PARE Salimata Nadège, BLAGNA A Kader
package back;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReponseDAO {

    public static final double NOTE_MAX = 20.0;

    /** Vrai si l'étudiant a déjà répondu à cet exercice. */
    public boolean dejaRepondu(int idEtudiant, int idExo) throws SQLException {
        String sql = "SELECT 1 FROM EXOREALISE WHERE IDEtudiant = ? AND IDExo = ?";
        try (Connection c = Connexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEtudiant);
            ps.setInt(2, idExo);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    /**
     * Corrige automatiquement la proposition puis l'enregistre.
     * @return la note obtenue (20 si correcte, 0 sinon)
     */
    public double soumettre(int idEtudiant, int idExo, String proposition) throws SQLException {
        try (Connection c = Connexion.get()) {
            String attendue;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT ReponseAttendue FROM EXERCICE WHERE IDExo = ?")) {
                ps.setInt(1, idExo);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new SQLException("Exercice introuvable.");
                    attendue = rs.getString(1);
                }
            }
            double note = attendue.trim().equalsIgnoreCase(proposition.trim()) ? NOTE_MAX : 0;

            String sql = "INSERT INTO EXOREALISE (IDExo, IDEtudiant, PropositionReponse, Note, DateSoumission) "
                       + "VALUES (?, ?, ?, ?, CURDATE())";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, idExo);
                ps.setInt(2, idEtudiant);
                ps.setString(3, proposition.trim());
                ps.setDouble(4, note);
                ps.executeUpdate();
            }
            return note;
        }
    }

    /** Lignes : {énoncé, réponse donnée, note, date}. */
    public List<String[]> details(int idEtudiant) throws SQLException {
        List<String[]> lignes = new ArrayList<>();
        String sql = "SELECT e.Ennonce, r.PropositionReponse, r.Note, r.DateSoumission "
                   + "FROM EXOREALISE r JOIN EXERCICE e ON r.IDExo = e.IDExo "
                   + "WHERE r.IDEtudiant = ? ORDER BY r.DateSoumission, e.IDExo";
        try (Connection c = Connexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEtudiant);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lignes.add(new String[]{rs.getString(1), rs.getString(2),
                            rs.getString(3) + " / 20", rs.getString(4)});
                }
            }
        }
        return lignes;
    }
}
