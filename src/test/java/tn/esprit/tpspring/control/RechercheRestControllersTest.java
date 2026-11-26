package tn.esprit.tpspring.control;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.tpspring.entity.Agence;
import tn.esprit.tpspring.entity.CategorieVehicule;
import tn.esprit.tpspring.entity.Maintenance;
import tn.esprit.tpspring.entity.Reservation;
import tn.esprit.tpspring.entity.Vehicule;
import tn.esprit.tpspring.service.interfaces.IAgenceService;
import tn.esprit.tpspring.service.interfaces.IMaintenanceService;
import tn.esprit.tpspring.service.interfaces.IReservationService;
import tn.esprit.tpspring.service.interfaces.IVehiculeService;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RechercheRestControllersTest {

    @SuppressWarnings("unchecked")
    private static <T> T recordingService(Class<T> iface, Map<String, Object[]> calls, Object returnValue) {
        return (T) Proxy.newProxyInstance(
                iface.getClassLoader(),
                new Class<?>[]{iface},
                (proxy, method, args) -> {
                    calls.put(method.getName(), args);
                    return returnValue;
                }
        );
    }

    @Test
    void vehiculeEndpoints_routeAndDelegateCorrectly() throws Exception {
        Map<String, Object[]> calls = new HashMap<>();
        Vehicule clio = Vehicule.builder().idVehicule(1L).marque("Renault").modele("Clio").build();
        IVehiculeService service = recordingService(IVehiculeService.class, calls, List.of(clio));
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new VehiculeRestController(service)).build();

        mvc.perform(get("/vehicule/rechercher-par-marque/Renault")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].marque").value("Renault"));
        mvc.perform(get("/vehicule/rechercher-par-categorie/SUV")).andExpect(status().isOk());
        mvc.perform(get("/vehicule/rechercher-disponibles")).andExpect(status().isOk());
        mvc.perform(get("/vehicule/rechercher-marque-contient/nau")).andExpect(status().isOk());
        mvc.perform(get("/vehicule/rechercher-modele-commence/Cli")).andExpect(status().isOk());
        mvc.perform(get("/vehicule/rechercher-tarif-superieur")).andExpect(status().isOk());
        mvc.perform(get("/vehicule/rechercher-tarif-inferieur")).andExpect(status().isOk());
        mvc.perform(get("/vehicule/rechercher-tarif-superieur-egal")).andExpect(status().isOk());
        mvc.perform(get("/vehicule/rechercher-marque-disponibles/Renault")).andExpect(status().isOk());
        mvc.perform(get("/vehicule/rechercher-categories")).andExpect(status().isOk());
        mvc.perform(get("/vehicule/rechercher-marque-tarif-inferieur/Renault")).andExpect(status().isOk());
        mvc.perform(get("/vehicule/disponibles-par-tarif-croissant")).andExpect(status().isOk());
        mvc.perform(get("/vehicule/tous-par-tarif-decroissant")).andExpect(status().isOk());

        assertEquals(13, calls.size());
        assertEquals(CategorieVehicule.SUV, calls.get("rechercherParCategorie")[0]);
        assertEquals(new BigDecimal("100"), calls.get("rechercherTarifSuperieurA")[0]);
        assertEquals(new BigDecimal("50"), calls.get("rechercherTarifInferieurA")[0]);
        assertEquals(new BigDecimal("80"), calls.get("rechercherTarifSuperieurOuEgalA")[0]);
        assertEquals(CategorieVehicule.SUV, calls.get("rechercherParCategories")[0]);
        assertEquals(CategorieVehicule.BERLINE, calls.get("rechercherParCategories")[1]);
    }

    @Test
    void agenceReservationMaintenanceEndpoints_routeAndDelegateCorrectly() throws Exception {
        Map<String, Object[]> agenceCalls = new HashMap<>();
        Map<String, Object[]> reservationCalls = new HashMap<>();
        Map<String, Object[]> maintenanceCalls = new HashMap<>();

        IAgenceService agenceService = recordingService(
                IAgenceService.class, agenceCalls,
                List.of(Agence.builder().idAgence(1L).nom("AutoLoc Nord").ville("Tunis").build()));
        IReservationService reservationService = recordingService(
                IReservationService.class, reservationCalls,
                List.of(Reservation.builder().idReservation(10L).build()));
        IMaintenanceService maintenanceService = recordingService(
                IMaintenanceService.class, maintenanceCalls,
                List.of(Maintenance.builder().idMaintenance(20L).build()));

        MockMvc agenceMvc = MockMvcBuilders.standaloneSetup(new AgenceRestController(agenceService)).build();
        MockMvc reservationMvc = MockMvcBuilders.standaloneSetup(new ReservationRestController(reservationService)).build();
        MockMvc maintenanceMvc = MockMvcBuilders.standaloneSetup(new MaintenanceRestController(maintenanceService)).build();

        agenceMvc.perform(get("/agence/rechercher-par-ville/Tunis")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ville").value("Tunis"));
        agenceMvc.perform(get("/agence/rechercher-nom-termine/Nord")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("AutoLoc Nord"));
        reservationMvc.perform(get("/reservation/rechercher-debut-apres").param("date", "2026-05-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idReservation").value(10));
        reservationMvc.perform(get("/reservation/rechercher-fin-avant").param("date", "2026-06-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idReservation").value(10));
        maintenanceMvc.perform(get("/maintenance/rechercher-fin-entre")
                        .param("dateDebut", "2026-03-01")
                        .param("dateFin", "2026-03-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idMaintenance").value(20));

        assertEquals(LocalDate.of(2026, 5, 1), reservationCalls.get("rechercherDateDebutApres")[0]);
        assertEquals(LocalDate.of(2026, 6, 1), reservationCalls.get("rechercherDateFinAvant")[0]);
        assertEquals(LocalDate.of(2026, 3, 1), maintenanceCalls.get("rechercherDateFinEntre")[0]);
        assertEquals(LocalDate.of(2026, 3, 31), maintenanceCalls.get("rechercherDateFinEntre")[1]);
    }
}
