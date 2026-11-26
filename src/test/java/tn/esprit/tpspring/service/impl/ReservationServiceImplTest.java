package tn.esprit.tpspring.service.impl;

import org.junit.jupiter.api.Test;
import tn.esprit.tpspring.entity.Reservation;
import tn.esprit.tpspring.repository.ReservationRepository;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReservationServiceImplTest {

    private static ReservationRepository fakeReservationRepository(List<Reservation> data) {
        return (ReservationRepository) Proxy.newProxyInstance(
                ReservationRepository.class.getClassLoader(),
                new Class<?>[]{ReservationRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findByDateDebutAfter" -> data.stream()
                            .filter(r -> r.getDateDebut().isAfter((LocalDate) args[0]))
                            .toList();
                    case "findByDateFinBefore" -> data.stream()
                            .filter(r -> r.getDateFin().isBefore((LocalDate) args[0]))
                            .toList();
                    default -> throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                }
        );
    }

    @Test
    void rechercherDateDebutApres_returnsReservationsAfterDate() {
        Reservation r1 = Reservation.builder().idReservation(1L)
                .dateDebut(LocalDate.of(2026, 5, 1))
                .dateFin(LocalDate.of(2026, 5, 5)).build();
        Reservation r2 = Reservation.builder().idReservation(2L)
                .dateDebut(LocalDate.of(2026, 6, 10))
                .dateFin(LocalDate.of(2026, 6, 15)).build();
        ReservationServiceImpl service = new ReservationServiceImpl(fakeReservationRepository(List.of(r1, r2)));

        List<Reservation> result = service.rechercherDateDebutApres(LocalDate.of(2026, 5, 15));

        assertEquals(1, result.size());
        assertEquals(2L, result.get(0).getIdReservation());
    }

    @Test
    void rechercherDateFinAvant_returnsReservationsBeforeDate() {
        Reservation r1 = Reservation.builder().idReservation(1L)
                .dateDebut(LocalDate.of(2026, 5, 1))
                .dateFin(LocalDate.of(2026, 5, 5)).build();
        Reservation r2 = Reservation.builder().idReservation(2L)
                .dateDebut(LocalDate.of(2026, 6, 10))
                .dateFin(LocalDate.of(2026, 6, 15)).build();
        ReservationServiceImpl service = new ReservationServiceImpl(fakeReservationRepository(List.of(r1, r2)));

        List<Reservation> result = service.rechercherDateFinAvant(LocalDate.of(2026, 5, 20));

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getIdReservation());
    }
}
