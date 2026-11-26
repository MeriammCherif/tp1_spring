package tn.esprit.tpspring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.tpspring.entity.Reservation;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 14. Reservations dont la date de debut est posterieure a une date donnee
    List<Reservation> findByDateDebutAfter(LocalDate date);

    // 15. Reservations dont la date de fin est anterieure a une date donnee
    List<Reservation> findByDateFinBefore(LocalDate date);
}
