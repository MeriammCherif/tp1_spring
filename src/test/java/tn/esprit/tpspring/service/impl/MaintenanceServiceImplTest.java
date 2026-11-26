package tn.esprit.tpspring.service.impl;

import org.junit.jupiter.api.Test;
import tn.esprit.tpspring.entity.Maintenance;
import tn.esprit.tpspring.repository.MaintenanceRepository;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MaintenanceServiceImplTest {

    private static MaintenanceRepository fakeMaintenanceRepository(List<Maintenance> data) {
        return (MaintenanceRepository) Proxy.newProxyInstance(
                MaintenanceRepository.class.getClassLoader(),
                new Class<?>[]{MaintenanceRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findByDateFinBetween" -> {
                        LocalDate start = (LocalDate) args[0];
                        LocalDate end = (LocalDate) args[1];
                        yield data.stream()
                                .filter(m -> !m.getDateFin().isBefore(start) && !m.getDateFin().isAfter(end))
                                .toList();
                    }
                    default -> throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                }
        );
    }

    @Test
    void rechercherDateFinEntre_returnsMaintenancesInRange() {
        Maintenance m1 = Maintenance.builder().idMaintenance(1L)
                .dateDebut(LocalDate.of(2026, 3, 1))
                .dateFin(LocalDate.of(2026, 3, 10)).build();
        Maintenance m2 = Maintenance.builder().idMaintenance(2L)
                .dateDebut(LocalDate.of(2026, 4, 1))
                .dateFin(LocalDate.of(2026, 4, 20)).build();
        MaintenanceServiceImpl service = new MaintenanceServiceImpl(fakeMaintenanceRepository(List.of(m1, m2)));

        List<Maintenance> result = service.rechercherDateFinEntre(
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2026, 3, 31));

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getIdMaintenance());
    }
}
