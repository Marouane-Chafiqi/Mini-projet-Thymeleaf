package ma.biblio.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Emprunt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public LocalDate dateEmprunt;
    public LocalDate dateRetourPrevue;
    public LocalDate dateRetourReelle;
    @Enumerated(EnumType.STRING) public Statut statut = Statut.EN_COURS;
    @ManyToOne(optional = false) public Livre livre;

    public Emprunt() {}
    public Emprunt(LocalDate debut, LocalDate prevue, Livre livre) {
        this.dateEmprunt = debut; this.dateRetourPrevue = prevue; this.livre = livre;
    }
}
