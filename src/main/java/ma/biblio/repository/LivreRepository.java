package ma.biblio.repository;

import java.util.List;
import ma.biblio.model.Livre;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface LivreRepository extends JpaRepository<Livre, Long> {
    @Query("select l from Livre l where (:categorie is null or l.categorie = :categorie) "
         + "and (:auteurId is null or l.auteur.id = :auteurId) "
         + "and (:disponible is null or l.disponible = :disponible)")
    List<Livre> filtrer(@Param("categorie") String categorie, @Param("auteurId") Long auteurId,
                        @Param("disponible") Boolean disponible);
}
