package ma.biblio;

import java.time.LocalDate;
import ma.biblio.model.*;
import ma.biblio.repository.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BiblioApplication {
    public static void main(String[] args) { SpringApplication.run(BiblioApplication.class, args); }

    // Données de démonstration (seulement si la base est vide)
    @Bean
    CommandLineRunner demo(AuteurRepository auteurs, LivreRepository livres, EmpruntRepository emprunts) {
        return args -> {
            if (auteurs.count() > 0) return;
            Auteur a = auteurs.save(new Auteur("Driss Chraïbi", "Marocaine"));
            Auteur b = auteurs.save(new Auteur("Victor Hugo", "Française"));
            Livre l1 = livres.save(new Livre("Le Passé simple", "DEMO-001", "Roman", LocalDate.of(1954, 1, 1), a));
            livres.save(new Livre("Les Misérables", "DEMO-002", "Roman", LocalDate.of(1862, 1, 1), b));
            l1.disponible = false;
            livres.save(l1);
            emprunts.save(new Emprunt(LocalDate.now().minusDays(20), LocalDate.now().minusDays(6), l1));
        };
    }
}
