package tn.esprit.tpspring.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.tpspring.entity.Agence;
import tn.esprit.tpspring.entity.CategorieVehicule;
import tn.esprit.tpspring.entity.Equipement;
import tn.esprit.tpspring.entity.StatutVehicule;
import tn.esprit.tpspring.entity.Vehicule;
import tn.esprit.tpspring.repository.AgenceRepository;
import tn.esprit.tpspring.repository.EquipementRepository;
import tn.esprit.tpspring.repository.VehiculeRepository;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class VehiculeServiceImplTest {

    @SuppressWarnings("unchecked")
    private static <T, ID, R> R fakeRepository(Class<R> repoClass, Map<ID, T> store) {
        return (R) Proxy.newProxyInstance(
                repoClass.getClassLoader(),
                new Class<?>[]{repoClass},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findById":
                            return Optional.ofNullable(store.get(args[0]));
                        case "save":
                            return args[0];
                        case "findByMarque":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> args[0].equals(v.getMarque()))
                                    .toList();
                        case "findByCategorie":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> args[0].equals(v.getCategorie()))
                                    .toList();
                        case "findByStatut":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> args[0].equals(v.getStatut()))
                                    .toList();
                        case "findByMarqueContaining":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> v.getMarque() != null && v.getMarque().contains((String) args[0]))
                                    .toList();
                        case "findByModeleStartingWith":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> v.getModele() != null && v.getModele().startsWith((String) args[0]))
                                    .toList();
                        case "findByTarifJournalierGreaterThan":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> v.getTarifJournalier().compareTo((BigDecimal) args[0]) > 0)
                                    .toList();
                        case "findByTarifJournalierLessThan":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> v.getTarifJournalier().compareTo((BigDecimal) args[0]) < 0)
                                    .toList();
                        case "findByTarifJournalierGreaterThanEqual":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> v.getTarifJournalier().compareTo((BigDecimal) args[0]) >= 0)
                                    .toList();
                        case "findByMarqueAndStatut":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> args[0].equals(v.getMarque()) && args[1].equals(v.getStatut()))
                                    .toList();
                        case "findByCategorieOrCategorie":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> args[0].equals(v.getCategorie()) || args[1].equals(v.getCategorie()))
                                    .toList();
                        case "findByMarqueAndTarifJournalierLessThan":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> args[0].equals(v.getMarque())
                                            && v.getTarifJournalier().compareTo((BigDecimal) args[1]) < 0)
                                    .toList();
                        case "findByStatutOrderByTarifJournalierAsc":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .filter(v -> args[0].equals(v.getStatut()))
                                    .sorted(Comparator.comparing(Vehicule::getTarifJournalier))
                                    .toList();
                        case "findAllByOrderByTarifJournalierDesc":
                            return ((Map<?, Vehicule>) store).values().stream()
                                    .sorted(Comparator.comparing(Vehicule::getTarifJournalier).reversed())
                                    .toList();
                        default:
                            throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                    }
                }
        );
    }

    @Test
    void affecterVehicule_assignsAgence() {
        Agence sfax = Agence.builder().idAgence(1L).ville("Sfax").build();
        Vehicule vehicule = Vehicule.builder().idVehicule(5L).marque("Clio").build();

        VehiculeServiceImpl service = new VehiculeServiceImpl(
                fakeRepository(VehiculeRepository.class, new HashMap<>(Map.of(5L, vehicule))),
                fakeRepository(AgenceRepository.class, new HashMap<>(Map.of(1L, sfax))),
                fakeRepository(EquipementRepository.class, new HashMap<>())
        );

        Vehicule result = service.affecterVehicule(5L, 1L);

        assertEquals(sfax, result.getAgence());
    }

    @Test
    void affecterEquipement_addsEquipementOnce() {
        Equipement siegeBebe = Equipement.builder().idEquipement(3L).libelle("Siege bebe").build();
        Vehicule vehicule = Vehicule.builder().idVehicule(5L).build();

        VehiculeServiceImpl service = new VehiculeServiceImpl(
                fakeRepository(VehiculeRepository.class, new HashMap<>(Map.of(5L, vehicule))),
                fakeRepository(AgenceRepository.class, new HashMap<>()),
                fakeRepository(EquipementRepository.class, new HashMap<>(Map.of(3L, siegeBebe)))
        );

        Vehicule first = service.affecterEquipement(5L, 3L);
        Vehicule second = service.affecterEquipement(5L, 3L);

        assertEquals(1, first.getEquipements().size());
        assertEquals(1, second.getEquipements().size());
        assertEquals(3L, second.getEquipements().get(0).getIdEquipement());
    }

    @Test
    void desaffecterEquipement_removesEquipement() {
        Equipement siegeBebe = Equipement.builder().idEquipement(3L).libelle("Siege bebe").build();
        Equipement gps = Equipement.builder().idEquipement(4L).libelle("GPS").build();
        Vehicule vehicule = Vehicule.builder()
                .idVehicule(5L)
                .equipements(new ArrayList<>(List.of(siegeBebe, gps)))
                .build();

        VehiculeServiceImpl service = new VehiculeServiceImpl(
                fakeRepository(VehiculeRepository.class, new HashMap<>(Map.of(5L, vehicule))),
                fakeRepository(AgenceRepository.class, new HashMap<>()),
                fakeRepository(EquipementRepository.class, new HashMap<>(Map.of(3L, siegeBebe)))
        );

        Vehicule result = service.desaffecterEquipement(5L, 3L);

        assertEquals(1, result.getEquipements().size());
        assertEquals(4L, result.getEquipements().get(0).getIdEquipement());
    }

    @Test
    void desaffecterEquipement_throwsNotFoundWhenEquipementMissing() {
        Vehicule vehicule = Vehicule.builder().idVehicule(5L).build();

        VehiculeServiceImpl service = new VehiculeServiceImpl(
                fakeRepository(VehiculeRepository.class, new HashMap<>(Map.of(5L, vehicule))),
                fakeRepository(AgenceRepository.class, new HashMap<>()),
                fakeRepository(EquipementRepository.class, new HashMap<>())
        );

        assertThrows(ResponseStatusException.class, () -> service.desaffecterEquipement(5L, 99L));
    }

    @Test
    void affecterPuisDesaffecterEquipement_cycleCompletSiegeBebe() {
        Equipement siegeBebe = Equipement.builder().idEquipement(3L).libelle("Siege bebe").build();
        Vehicule vehicule = Vehicule.builder().idVehicule(5L).marque("Clio").build();

        VehiculeServiceImpl service = new VehiculeServiceImpl(
                fakeRepository(VehiculeRepository.class, new HashMap<>(Map.of(5L, vehicule))),
                fakeRepository(AgenceRepository.class, new HashMap<>()),
                fakeRepository(EquipementRepository.class, new HashMap<>(Map.of(3L, siegeBebe)))
        );

        Vehicule avecSiege = service.affecterEquipement(5L, 3L);
        assertEquals(1, avecSiege.getEquipements().size());

        Vehicule apresRetour = service.desaffecterEquipement(5L, 3L);
        assertTrue(apresRetour.getEquipements().isEmpty());
    }

    @Test
    void affecterVehicule_throwsNotFoundWhenAgenceMissing() {
        Vehicule vehicule = Vehicule.builder().idVehicule(5L).build();

        VehiculeServiceImpl service = new VehiculeServiceImpl(
                fakeRepository(VehiculeRepository.class, new HashMap<>(Map.of(5L, vehicule))),
                fakeRepository(AgenceRepository.class, new HashMap<>()),
                fakeRepository(EquipementRepository.class, new HashMap<>())
        );

        assertThrows(ResponseStatusException.class, () -> service.affecterVehicule(5L, 99L));
    }

    private VehiculeServiceImpl serviceWithSampleCatalogue() {
        Map<Long, Vehicule> vehicules = new HashMap<>(Map.of(
                1L, Vehicule.builder().idVehicule(1L).marque("Renault").modele("Clio")
                        .categorie(CategorieVehicule.CITADINE).tarifJournalier(new BigDecimal("45"))
                        .statut(StatutVehicule.DISPONIBLE).build(),
                2L, Vehicule.builder().idVehicule(2L).marque("Renault").modele("Austral")
                        .categorie(CategorieVehicule.SUV).tarifJournalier(new BigDecimal("120"))
                        .statut(StatutVehicule.LOUE).build(),
                3L, Vehicule.builder().idVehicule(3L).marque("Peugeot").modele("508")
                        .categorie(CategorieVehicule.BERLINE).tarifJournalier(new BigDecimal("80"))
                        .statut(StatutVehicule.DISPONIBLE).build(),
                4L, Vehicule.builder().idVehicule(4L).marque("Dacia").modele("Duster")
                        .categorie(CategorieVehicule.SUV).tarifJournalier(new BigDecimal("95"))
                        .statut(StatutVehicule.DISPONIBLE).build()
        ));
        return new VehiculeServiceImpl(
                fakeRepository(VehiculeRepository.class, vehicules),
                fakeRepository(AgenceRepository.class, new HashMap<>()),
                fakeRepository(EquipementRepository.class, new HashMap<>())
        );
    }

    @Test
    void recherchesSimplesEtPartielles_returnExpectedVehicules() {
        VehiculeServiceImpl service = serviceWithSampleCatalogue();

        assertEquals(2, service.rechercherParMarque("Renault").size());
        assertEquals(2, service.rechercherParCategorie(CategorieVehicule.SUV).size());
        assertEquals(3, service.rechercherVehiculesDisponibles().size());
        assertEquals(2, service.rechercherParMarqueContenant("nau").size());
        assertEquals(1, service.rechercherParModeleCommencantPar("Cli").size());
    }

    @Test
    void comparaisonsEtCriteresCombinesEtTri_returnExpectedVehicules() {
        VehiculeServiceImpl service = serviceWithSampleCatalogue();

        assertEquals(1, service.rechercherTarifSuperieurA(new BigDecimal("100")).size());
        assertEquals(1, service.rechercherTarifInferieurA(new BigDecimal("50")).size());
        assertEquals(3, service.rechercherTarifSuperieurOuEgalA(new BigDecimal("80")).size());
        assertEquals(1, service.rechercherParMarqueEtDisponibles("Renault").size());
        assertEquals(3, service.rechercherParCategories(CategorieVehicule.SUV, CategorieVehicule.BERLINE).size());
        assertEquals(1, service.rechercherParMarqueEtTarifInferieurA("Renault", new BigDecimal("100")).size());

        List<Vehicule> asc = service.rechercherDisponiblesTriesParTarifAsc();
        assertEquals(List.of(1L, 3L, 4L), asc.stream().map(Vehicule::getIdVehicule).toList());

        List<Vehicule> desc = service.rechercherTousTriesParTarifDesc();
        assertEquals(List.of(2L, 4L, 3L, 1L), desc.stream().map(Vehicule::getIdVehicule).toList());
    }
}
