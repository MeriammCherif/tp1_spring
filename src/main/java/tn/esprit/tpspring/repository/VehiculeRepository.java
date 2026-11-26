package tn.esprit.tpspring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.tpspring.entity.CategorieVehicule;
import tn.esprit.tpspring.entity.StatutVehicule;
import tn.esprit.tpspring.entity.Vehicule;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    // 1. Vehicules ayant une marque precise
    List<Vehicule> findByMarque(String marque);

    // 2. Vehicules d'une categorie donnee
    List<Vehicule> findByCategorie(CategorieVehicule categorie);

    // 3. Vehicules ayant un statut donne (ex: DISPONIBLE)
    List<Vehicule> findByStatut(StatutVehicule statut);

    // 5. Vehicules dont la marque contient une chaine saisie
    List<Vehicule> findByMarqueContaining(String marque);

    // 6. Vehicules dont le modele commence par une chaine saisie
    List<Vehicule> findByModeleStartingWith(String modele);

    // 8. Vehicules dont le tarif est superieur a un montant donne
    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);

    // 9. Vehicules dont le tarif est inferieur a un montant donne
    List<Vehicule> findByTarifJournalierLessThan(BigDecimal tarif);

    // 10. Vehicules dont le tarif est superieur ou egal a un montant donne
    List<Vehicule> findByTarifJournalierGreaterThanEqual(BigDecimal tarif);

    // 11. Vehicules d'une marque donnee ET ayant un statut donne
    List<Vehicule> findByMarqueAndStatut(String marque, StatutVehicule statut);

    // 12. Vehicules appartenant a une categorie OU une autre
    List<Vehicule> findByCategorieOrCategorie(CategorieVehicule categorie1, CategorieVehicule categorie2);

    // 13. Vehicules d'une marque donnee ET dont le tarif est inferieur a un montant donne
    List<Vehicule> findByMarqueAndTarifJournalierLessThan(String marque, BigDecimal tarif);

    // 17. Vehicules ayant un statut donne classes par tarif croissant
    List<Vehicule> findByStatutOrderByTarifJournalierAsc(StatutVehicule statut);

    // 18. Tous les vehicules classes par tarif decroissant
    List<Vehicule> findAllByOrderByTarifJournalierDesc();
}
