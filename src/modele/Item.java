// Nom1 Prenom1, Nom2 Prenom2
package modele;

/** Élément de liste déroulante : un identifiant, un libellé affiché et un détail. */
public class Item {
    public final int id;
    public final String libelle;
    public final String detail;

    public Item(int id, String libelle, String detail) {
        this.id = id;
        this.libelle = libelle;
        this.detail = detail;
    }

    @Override
    public String toString() { return libelle; }
}
