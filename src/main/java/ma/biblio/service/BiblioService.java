package ma.biblio.service;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import ma.biblio.model.*;
import ma.biblio.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class BiblioService {
    private final LivreRepository livres;
    private final AuteurRepository auteurs;
    private final EmpruntRepository emprunts;

    public BiblioService(LivreRepository l, AuteurRepository a, EmpruntRepository e) {
        livres = l; auteurs = a; emprunts = e;
    }

    private ResponseStatusException erreur(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    private Livre livre(Long id) {
        return livres.findById(id).orElseThrow(() -> erreur("Livre introuvable"));
    }

    public Livre enregistrer(Long id, Livre saisie) {
        if (saisie.titre == null || saisie.titre.isBlank()) throw erreur("Le titre est obligatoire");
        if (saisie.auteur == null || saisie.auteur.id == null) throw erreur("Choisissez un auteur");
        saisie.auteur = auteurs.findById(saisie.auteur.id).orElseThrow(() -> erreur("Auteur introuvable"));
        saisie.id = id;
        saisie.disponible = id == null || livre(id).disponible;
        return livres.save(saisie);
    }

    public Livre disponibilite(Long id, boolean valeur) {
        if (valeur && emprunts.existsByLivreIdAndDateRetourReelleIsNull(id))
            throw erreur("Livre emprunté : enregistrez d'abord le retour");
        Livre l = livre(id);
        l.disponible = valeur;
        return l;
    }

    public void supprimer(Long id) {
        if (emprunts.existsByLivreId(id)) throw erreur("Ce livre a un historique d'emprunts");
        livres.deleteById(id);
    }

    public Emprunt emprunter(Long livreId, int jours) {
        Livre l = livre(livreId);
        if (!l.disponible) throw erreur("Livre indisponible");
        if (jours < 1) throw erreur("La durée doit être d'au moins 1 jour");
        l.disponible = false;
        return emprunts.save(new Emprunt(LocalDate.now(), LocalDate.now().plusDays(jours), l));
    }

    public Emprunt retourner(Long id) {
        Emprunt e = emprunts.findById(id).orElseThrow(() -> erreur("Emprunt introuvable"));
        if (e.dateRetourReelle != null) throw erreur("Déjà retourné");
        e.dateRetourReelle = LocalDate.now();
        e.statut = Statut.RETOURNE;
        e.livre.disponible = true;
        return e;
    }

    private List<Emprunt> actualiser(List<Emprunt> liste) {
        liste.forEach(e -> {
            if (e.dateRetourReelle == null && e.dateRetourPrevue.isBefore(LocalDate.now()))
                e.statut = Statut.EN_RETARD;
        });
        return liste;
    }

    public List<Emprunt> rechercher(Statut statut, LocalDate du, LocalDate au) {
        var liste = emprunts.findByDateEmpruntBetween(
            du == null ? LocalDate.of(1900, 1, 1) : du, au == null ? LocalDate.of(2999, 12, 31) : au);
        return actualiser(liste).stream().filter(e -> statut == null || e.statut == statut).toList();
    }

    public Map<String, Object> statistiques() {
        var tous = emprunts.findAll();
        var parMois = tous.stream().collect(Collectors.groupingBy(
            e -> YearMonth.from(e.dateEmprunt).toString(), TreeMap::new, Collectors.counting()));
        var parAuteur = tous.stream().collect(Collectors.groupingBy(e -> e.livre.auteur.nom, Collectors.counting()));
        var top = parAuteur.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed()).limit(5)
            .map(x -> Map.of("auteur", x.getKey(), "total", x.getValue())).toList();
        long retours = tous.stream().filter(e -> e.dateRetourReelle != null).count();
        long enRetard = tous.stream().filter(e -> e.dateRetourReelle != null
            && e.dateRetourReelle.isAfter(e.dateRetourPrevue)).count();
        return Map.of("parMois", parMois, "topAuteurs", top,
            "tauxRetard", retours == 0 ? 0.0 : Math.round(1000.0 * enRetard / retours) / 10.0);
    }
}
