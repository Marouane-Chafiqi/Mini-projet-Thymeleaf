package ma.biblio.repository;

import java.time.LocalDate;
import java.util.List;
import ma.biblio.model.Emprunt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {
    List<Emprunt> findByDateEmpruntBetween(LocalDate du, LocalDate au);
    boolean existsByLivreId(Long livreId);
    boolean existsByLivreIdAndDateRetourReelleIsNull(Long livreId);
}
