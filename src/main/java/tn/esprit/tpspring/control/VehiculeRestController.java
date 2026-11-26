package tn.esprit.tpspring.control;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tpspring.entity.CategorieVehicule;
import tn.esprit.tpspring.entity.Vehicule;
import tn.esprit.tpspring.service.interfaces.IVehiculeService;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Gestion Vehicule")
@RestController
@AllArgsConstructor
@RequestMapping("/vehicule")
public class VehiculeRestController {

    private IVehiculeService vehiculeService;

    // http://localhost:8089/autoloc/vehicule/retrieve-all-vehicules
    @Operation(description = "Recuperer tous les vehicules de la base de donnees")
    @GetMapping("/retrieve-all-vehicules")
    public List<Vehicule> getVehicules() {
        List<Vehicule> listVehicules = vehiculeService.retrieveAllVehicules();
        return listVehicules;
    }

    // http://localhost:8089/autoloc/vehicule/retrieve-vehicule/8
    @Operation(description = "Recuperer un vehicule par son identifiant")
    @GetMapping("/retrieve-vehicule/{vehicule-id}")
    public Vehicule retrieveVehicule(@PathVariable("vehicule-id") Long vehiculeId) {
        Vehicule vehicule = vehiculeService.retrieveVehicule(vehiculeId);
        return vehicule;
    }

    // http://localhost:8089/autoloc/vehicule/add-vehicule
    @Operation(description = "Ajouter un nouveau vehicule")
    @PostMapping("/add-vehicule")
    public Vehicule addVehicule(@RequestBody Vehicule c) {
        Vehicule vehicule = vehiculeService.addVehicule(c);
        return vehicule;
    }

    // http://localhost:8089/autoloc/vehicule/remove-vehicule/8
    @Operation(description = "Supprimer un vehicule par son identifiant")
    @DeleteMapping("/remove-vehicule/{vehicule-id}")
    public void removeVehicule(@PathVariable("vehicule-id") Long vehiculeId) {
        vehiculeService.removeVehicule(vehiculeId);
    }

    // http://localhost:8089/autoloc/vehicule/modify-vehicule
    @Operation(description = "Modifier un vehicule existant (envoyer son identifiant)")
    @PutMapping("/modify-vehicule")
    public Vehicule modifyVehicule(@RequestBody Vehicule c) {
        Vehicule vehicule = vehiculeService.modifyVehicule(c);
        return vehicule;
    }

    // http://localhost:8089/autoloc/vehicule/affecter-vehicule/8/1
    @Operation(description = "Affecter un vehicule a une agence")
    @PutMapping("/affecter-vehicule/{vehicule-id}/{agence-id}")
    public Vehicule affecterVehicule(@PathVariable("vehicule-id") Long idVehicule,
                                     @PathVariable("agence-id") Long idAgence) {
        return vehiculeService.affecterVehicule(idVehicule, idAgence);
    }

    // http://localhost:8089/autoloc/vehicule/affecter-equipement/8/2
    @Operation(description = "Affecter un equipement a un vehicule")
    @PutMapping("/affecter-equipement/{vehicule-id}/{equipement-id}")
    public Vehicule affecterEquipement(@PathVariable("vehicule-id") Long idVehicule,
                                       @PathVariable("equipement-id") Long idEquipement) {
        return vehiculeService.affecterEquipement(idVehicule, idEquipement);
    }

    // http://localhost:8089/autoloc/vehicule/desaffecter-equipement/8/2
    @Operation(description = "Desaffecter un equipement d'un vehicule")
    @PutMapping("/desaffecter-equipement/{vehicule-id}/{equipement-id}")
    public Vehicule desaffecterEquipement(@PathVariable("vehicule-id") Long idVehicule,
                                          @PathVariable("equipement-id") Long idEquipement) {
        return vehiculeService.desaffecterEquipement(idVehicule, idEquipement);
    }

    // http://localhost:8089/autoloc/vehicule/rechercher-par-marque/Renault
    @Operation(description = "Rechercher tous les vehicules ayant une marque precise")
    @GetMapping("/rechercher-par-marque/{marque}")
    public List<Vehicule> getVehiculesByMarque(@PathVariable("marque") String marque) {
        return vehiculeService.rechercherParMarque(marque);
    }

    // http://localhost:8089/autoloc/vehicule/rechercher-par-categorie/SUV
    @Operation(description = "Rechercher tous les vehicules d'une categorie donnee")
    @GetMapping("/rechercher-par-categorie/{categorie}")
    public List<Vehicule> getVehiculesByCategorie(@PathVariable("categorie") CategorieVehicule categorie) {
        return vehiculeService.rechercherParCategorie(categorie);
    }

    // http://localhost:8089/autoloc/vehicule/rechercher-disponibles
    @Operation(description = "Rechercher les vehicules ayant un statut DISPONIBLE")
    @GetMapping("/rechercher-disponibles")
    public List<Vehicule> getVehiculesDisponibles() {
        return vehiculeService.rechercherVehiculesDisponibles();
    }

    // http://localhost:8089/autoloc/vehicule/rechercher-marque-contient/Ren
    @Operation(description = "Rechercher les vehicules dont la marque contient une chaine saisie")
    @GetMapping("/rechercher-marque-contient/{chaine}")
    public List<Vehicule> getVehiculesByMarqueContenant(@PathVariable("chaine") String chaine) {
        return vehiculeService.rechercherParMarqueContenant(chaine);
    }

    // http://localhost:8089/autoloc/vehicule/rechercher-modele-commence/Cli
    @Operation(description = "Rechercher les vehicules dont le modele commence par une chaine saisie")
    @GetMapping("/rechercher-modele-commence/{prefixe}")
    public List<Vehicule> getVehiculesByModeleCommencantPar(@PathVariable("prefixe") String prefixe) {
        return vehiculeService.rechercherParModeleCommencantPar(prefixe);
    }

    // http://localhost:8089/autoloc/vehicule/rechercher-tarif-superieur?tarif=100
    @Operation(description = "Rechercher les vehicules dont le tarif est superieur a un montant donne (100 DT par defaut)")
    @GetMapping("/rechercher-tarif-superieur")
    public List<Vehicule> getVehiculesTarifSuperieur(@RequestParam(defaultValue = "100") BigDecimal tarif) {
        return vehiculeService.rechercherTarifSuperieurA(tarif);
    }

    // http://localhost:8089/autoloc/vehicule/rechercher-tarif-inferieur?tarif=50
    @Operation(description = "Rechercher les vehicules dont le tarif est inferieur a un montant donne (50 DT par defaut)")
    @GetMapping("/rechercher-tarif-inferieur")
    public List<Vehicule> getVehiculesTarifInferieur(@RequestParam(defaultValue = "50") BigDecimal tarif) {
        return vehiculeService.rechercherTarifInferieurA(tarif);
    }

    // http://localhost:8089/autoloc/vehicule/rechercher-tarif-superieur-egal?tarif=80
    @Operation(description = "Rechercher les vehicules dont le tarif est superieur ou egal a un montant donne (80 DT par defaut)")
    @GetMapping("/rechercher-tarif-superieur-egal")
    public List<Vehicule> getVehiculesTarifSuperieurOuEgal(@RequestParam(defaultValue = "80") BigDecimal tarif) {
        return vehiculeService.rechercherTarifSuperieurOuEgalA(tarif);
    }

    // http://localhost:8089/autoloc/vehicule/rechercher-marque-disponibles/Renault
    @Operation(description = "Rechercher les vehicules d'une marque donnee ET ayant le statut DISPONIBLE")
    @GetMapping("/rechercher-marque-disponibles/{marque}")
    public List<Vehicule> getVehiculesByMarqueDisponibles(@PathVariable("marque") String marque) {
        return vehiculeService.rechercherParMarqueEtDisponibles(marque);
    }

    // http://localhost:8089/autoloc/vehicule/rechercher-categories?cat1=SUV&cat2=BERLINE
    @Operation(description = "Rechercher les vehicules appartenant a la categorie SUV OU BERLINE (par defaut)")
    @GetMapping("/rechercher-categories")
    public List<Vehicule> getVehiculesByCategories(
            @RequestParam(defaultValue = "SUV") CategorieVehicule cat1,
            @RequestParam(defaultValue = "BERLINE") CategorieVehicule cat2) {
        return vehiculeService.rechercherParCategories(cat1, cat2);
    }

    // http://localhost:8089/autoloc/vehicule/rechercher-marque-tarif-inferieur/Renault?tarif=100
    @Operation(description = "Rechercher les vehicules d'une marque donnee ET dont le tarif est inferieur a 100 DT (par defaut)")
    @GetMapping("/rechercher-marque-tarif-inferieur/{marque}")
    public List<Vehicule> getVehiculesByMarqueEtTarifInferieur(
            @PathVariable("marque") String marque,
            @RequestParam(defaultValue = "100") BigDecimal tarif) {
        return vehiculeService.rechercherParMarqueEtTarifInferieurA(marque, tarif);
    }

    // http://localhost:8089/autoloc/vehicule/disponibles-par-tarif-croissant
    @Operation(description = "Afficher les vehicules disponibles classes par tarif croissant")
    @GetMapping("/disponibles-par-tarif-croissant")
    public List<Vehicule> getVehiculesDisponiblesTriesParTarifAsc() {
        return vehiculeService.rechercherDisponiblesTriesParTarifAsc();
    }

    // http://localhost:8089/autoloc/vehicule/tous-par-tarif-decroissant
    @Operation(description = "Afficher les vehicules classes par tarif decroissant")
    @GetMapping("/tous-par-tarif-decroissant")
    public List<Vehicule> getVehiculesTriesParTarifDesc() {
        return vehiculeService.rechercherTousTriesParTarifDesc();
    }
}
