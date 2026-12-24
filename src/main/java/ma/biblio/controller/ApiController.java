package ma.biblio.controller;

import java.time.LocalDate;
import java.util.*;
import ma.biblio.model.*;
import ma.biblio.repository.*;
import ma.biblio.service.BiblioService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final BiblioService service;
    private final LivreRepository livres;
    private final AuteurRepository auteurs;

    public ApiController(BiblioService s, LivreRepository l, AuteurRepository a) {
        service = s; livres = l; auteurs = a;
    }

    @GetMapping("/auteurs") List<Auteur> auteurs() { return auteurs.findAll(); }
    @PostMapping("/auteurs") Auteur ajouter(@RequestBody Auteur a) { a.id = null; return auteurs.save(a); }

    @GetMapping("/livres") List<Livre> livres(@RequestParam(required = false) String categorie,
            @RequestParam(required = false) Long auteurId, @RequestParam(required = false) Boolean disponible) {
        return livres.filtrer(categorie == null || categorie.isBlank() ? null : categorie, auteurId, disponible);
    }
    @PostMapping("/livres") Livre creer(@RequestBody Livre l) { return service.enregistrer(null, l); }
    @PutMapping("/livres/{id}") Livre modifier(@PathVariable Long id, @RequestBody Livre l) { return service.enregistrer(id, l); }
    @PatchMapping("/livres/{id}/disponible") Livre dispo(@PathVariable Long id, @RequestParam boolean valeur) {
        return service.disponibilite(id, valeur);
    }
    @DeleteMapping("/livres/{id}") void supprimer(@PathVariable Long id) { service.supprimer(id); }

    @GetMapping("/emprunts") List<Emprunt> emprunts(@RequestParam(required = false) Statut statut,
            @RequestParam(required = false) LocalDate du, @RequestParam(required = false) LocalDate au) {
        return service.rechercher(statut, du, au);
    }
    @PostMapping("/emprunts") Emprunt emprunter(@RequestParam Long livreId, @RequestParam(defaultValue = "14") int jours) {
        return service.emprunter(livreId, jours);
    }
    @PutMapping("/emprunts/{id}/retour") Emprunt retour(@PathVariable Long id) { return service.retourner(id); }

    @GetMapping("/stats") Map<String, Object> stats() { return service.statistiques(); }
}
