package tn.esprit.tpspring.service.interfaces;

import tn.esprit.tpspring.entity.CategorieVehicule;
import tn.esprit.tpspring.entity.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService {

    List<Vehicule> retrieveAllVehicules();

    Vehicule retrieveVehicule(Long vehiculeId);

    Vehicule addVehicule(Vehicule vehicule);

    void removeVehicule(Long vehiculeId);

    Vehicule modifyVehicule(Vehicule vehicule);

    Vehicule affecterVehicule(Long idVehicule, Long idAgence);

    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);

    Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement);

    List<Vehicule> rechercherParMarque(String marque);

    List<Vehicule> rechercherParCategorie(CategorieVehicule categorie);

    List<Vehicule> rechercherVehiculesDisponibles();

    List<Vehicule> rechercherParMarqueContenant(String chaine);

    List<Vehicule> rechercherParModeleCommencantPar(String prefixe);

    List<Vehicule> rechercherTarifSuperieurA(BigDecimal tarif);

    List<Vehicule> rechercherTarifInferieurA(BigDecimal tarif);

    List<Vehicule> rechercherTarifSuperieurOuEgalA(BigDecimal tarif);

    List<Vehicule> rechercherParMarqueEtDisponibles(String marque);

    List<Vehicule> rechercherParCategories(CategorieVehicule categorie1, CategorieVehicule categorie2);

    List<Vehicule> rechercherParMarqueEtTarifInferieurA(String marque, BigDecimal tarif);

    List<Vehicule> rechercherDisponiblesTriesParTarifAsc();

    List<Vehicule> rechercherTousTriesParTarifDesc();
}
