package tn.esprit.tpspring.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.tpspring.entity.Agence;
import tn.esprit.tpspring.entity.Employe;
import tn.esprit.tpspring.repository.AgenceRepository;
import tn.esprit.tpspring.repository.EmployeRepository;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EmployeServiceImplTest {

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
                        default:
                            throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                    }
                }
        );
    }

    @Test
    void desaffecterEmploye_detachesAgence() {
        Agence sfax = Agence.builder().idAgence(1L).ville("Sfax").build();
        Employe employe = Employe.builder().idEmploye(10L).nom("Ben Ali").agence(sfax).build();

        Map<Long, Employe> employes = new HashMap<>(Map.of(10L, employe));
        Map<Long, Agence> agences = new HashMap<>(Map.of(1L, sfax));
        EmployeServiceImpl service = new EmployeServiceImpl(
                fakeRepository(EmployeRepository.class, employes),
                fakeRepository(AgenceRepository.class, agences)
        );

        Employe result = service.desaffecterEmploye(10L);

        assertNull(result.getAgence());
    }

    @Test
    void affecterEmploye_assignsAgence() {
        Agence tunis = Agence.builder().idAgence(2L).ville("Tunis").build();
        Employe employe = Employe.builder().idEmploye(10L).nom("Ben Ali").build();

        Map<Long, Employe> employes = new HashMap<>(Map.of(10L, employe));
        Map<Long, Agence> agences = new HashMap<>(Map.of(2L, tunis));
        EmployeServiceImpl service = new EmployeServiceImpl(
                fakeRepository(EmployeRepository.class, employes),
                fakeRepository(AgenceRepository.class, agences)
        );

        Employe result = service.affecterEmploye(10L, 2L);

        assertEquals(tunis, result.getAgence());
    }

    @Test
    void affecterEmploye_throwsNotFoundWhenAgenceMissing() {
        Employe employe = Employe.builder().idEmploye(10L).build();
        Map<Long, Employe> employes = new HashMap<>(Map.of(10L, employe));
        Map<Long, Agence> agences = new HashMap<>();
        EmployeServiceImpl service = new EmployeServiceImpl(
                fakeRepository(EmployeRepository.class, employes),
                fakeRepository(AgenceRepository.class, agences)
        );

        assertThrows(ResponseStatusException.class, () -> service.affecterEmploye(10L, 99L));
    }

    @Test
    void transfertEmploye_desaffectePuisAffecteNouvelleAgence() {
        Agence sfax = Agence.builder().idAgence(1L).ville("Sfax").build();
        Agence tunis = Agence.builder().idAgence(2L).ville("Tunis").build();
        Employe employe = Employe.builder().idEmploye(10L).nom("Ben Ali").agence(sfax).build();

        Map<Long, Employe> employes = new HashMap<>(Map.of(10L, employe));
        Map<Long, Agence> agences = new HashMap<>(Map.of(1L, sfax, 2L, tunis));
        EmployeServiceImpl service = new EmployeServiceImpl(
                fakeRepository(EmployeRepository.class, employes),
                fakeRepository(AgenceRepository.class, agences)
        );

        Employe desaffecte = service.desaffecterEmploye(10L);
        assertNull(desaffecte.getAgence());

        Employe mute = service.affecterEmploye(10L, 2L);
        assertEquals(tunis, mute.getAgence());
    }

    @Test
    void desaffecterEmploye_throwsNotFoundWhenEmployeMissing() {
        EmployeServiceImpl service = new EmployeServiceImpl(
                fakeRepository(EmployeRepository.class, new HashMap<>()),
                fakeRepository(AgenceRepository.class, new HashMap<>())
        );

        assertThrows(ResponseStatusException.class, () -> service.desaffecterEmploye(99L));
    }
}
