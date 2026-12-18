// TRAORE Inoussa, PARE Salimata Nadège, BLAGNA A Kader
package back;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Seul endroit où sont écrits les identifiants d'accès à la base. */
public class Connexion {
    private static final String URL = "jdbc:mysql://localhost:3306/mabase"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String UTILISATEUR = "root";
    private static final String MOT_DE_PASSE = "123MySQL@.";

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, UTILISATEUR, MOT_DE_PASSE);
    }
}
