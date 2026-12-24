package ma.biblio.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.*;

@Entity
public class Auteur {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public String nom;
    public String nationalite;
    @JsonIgnore @OneToMany(mappedBy = "auteur") public List<Livre> livres = new ArrayList<>();

    public Auteur() {}
    public Auteur(String nom, String nationalite) { this.nom = nom; this.nationalite = nationalite; }
}
