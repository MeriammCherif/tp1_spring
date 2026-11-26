package tn.esprit.tpspring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.tpspring.entity.Maintenance;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {

    // 16. Maintenances dont la date de fin est comprise entre deux dates
    List<Maintenance> findByDateFinBetween(LocalDate dateDebut, LocalDate dateFin);
}
