package ma.biblio.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Livre {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public String titre;
    @Column(unique = true) public String isbn;
    public String categorie;
    public LocalDate dateParution;
    public boolean disponible = true;
    @ManyToOne(optional = false) public Auteur auteur;

    public Livre() {}
    public Livre(String titre, String isbn, String categorie, LocalDate date, Auteur auteur) {
        this.titre = titre; this.isbn = isbn; this.categorie = categorie;
        this.dateParution = date; this.auteur = auteur;
    }
}
