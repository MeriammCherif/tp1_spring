package tn.esprit.tpspring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.tpspring.entity.Agence;

import java.util.List;

@Repository
public interface AgenceRepository extends JpaRepository<Agence, Long> {

    // 4. Agences situees dans une ville donnee
    List<Agence> findByVille(String ville);

    // 7. Agences dont le nom se termine par une chaine saisie
    List<Agence> findByNomEndingWith(String suffix);
}
