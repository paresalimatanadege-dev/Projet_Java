// Nom1 Prenom1, Nom2 Prenom2
package back;

import modele.Item;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDAO {

    /** Empreinte SHA-256 en hexadécimal : le mot de passe n'est jamais stocké en clair. */
    public static String hacher(String motDePasse) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] octets = sha.digest(motDePasse.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : octets) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public void ajouter(String nom, String prenom, String motDePasse) throws SQLException {
        String sql = "INSERT INTO ETUDIANT (NomEtudiant, PrenomEtudiant, MotDePasse) VALUES (?, ?, ?)";
        try (Connection c = Connexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setString(3, hacher(motDePasse));
            ps.executeUpdate();
        }
    }

    /** Vrai si le mot de passe saisi correspond à celui de l'étudiant. */
    public boolean verifier(int idEtudiant, String motDePasse) throws SQLException {
        String sql = "SELECT MotDePasse FROM ETUDIANT WHERE IDEtudiant = ?";
        try (Connection c = Connexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEtudiant);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                byte[] attendu = rs.getString(1).getBytes(StandardCharsets.UTF_8);
                byte[] saisi = hacher(motDePasse).getBytes(StandardCharsets.UTF_8);
                return MessageDigest.isEqual(attendu, saisi);
            }
        }
    }

    public List<Item> lister() throws SQLException {
        List<Item> liste = new ArrayList<>();
        String sql = "SELECT IDEtudiant, NomEtudiant, PrenomEtudiant FROM ETUDIANT ORDER BY NomEtudiant";
        try (Connection c = Connexion.get(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String nom = rs.getString(2) + " " + rs.getString(3);
                liste.add(new Item(rs.getInt(1), nom, nom));
            }
        }
        return liste;
    }

    /** Retourne la moyenne, ou null si l'étudiant n'a encore aucune note. */
    public Double moyenne(int idEtudiant) throws SQLException {
        String sql = "SELECT AVG(Note) FROM EXOREALISE WHERE IDEtudiant = ?";
        try (Connection c = Connexion.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idEtudiant);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double m = rs.getDouble(1);
                    return rs.wasNull() ? null : m;
                }
            }
        }
        return null;
    }
}
