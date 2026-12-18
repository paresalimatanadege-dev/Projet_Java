// TRAORE Inoussa, PARE Salimata Nadège, BLAGNA A Kader
package back;

import modele.Item;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExerciceDAO {

    /** Libellé = "Exercice n - thème", détail = énoncé complet. */
    public List<Item> lister() throws SQLException {
        List<Item> liste = new ArrayList<>();
        String sql = "SELECT e.IDExo, t.NommTheme, e.Difficulte, e.Ennonce "
                   + "FROM EXERCICE e JOIN THEME t ON e.IDTheme = t.IDTheme "
                   + "ORDER BY t.NommTheme, e.IDExo";
        try (Connection c = Connexion.get(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String libelle = "Exercice " + rs.getInt(1) + " - " + rs.getString(2)
                        + " (difficulté " + rs.getInt(3) + "/3)";
                liste.add(new Item(rs.getInt(1), libelle, rs.getString(4)));
            }
        }
        return liste;
    }
}
