package tn.esprit.tpspring.service.impl;

import org.junit.jupiter.api.Test;
import tn.esprit.tpspring.entity.Agence;
import tn.esprit.tpspring.repository.AgenceRepository;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AgenceServiceImplTest {

    private static AgenceRepository fakeAgenceRepository(List<Agence> data) {
        return (AgenceRepository) Proxy.newProxyInstance(
                AgenceRepository.class.getClassLoader(),
                new Class<?>[]{AgenceRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findByVille" -> data.stream()
                            .filter(a -> args[0].equals(a.getVille()))
                            .toList();
                    case "findByNomEndingWith" -> data.stream()
                            .filter(a -> a.getNom() != null && a.getNom().endsWith((String) args[0]))
                            .toList();
                    default -> throw new UnsupportedOperationException("Unexpected method: " + method.getName());
                }
        );
    }

    @Test
    void rechercherParVille_returnsMatchingAgences() {
        Agence tunis = Agence.builder().idAgence(1L).nom("AutoLoc Lac").ville("Tunis").build();
        Agence sfax = Agence.builder().idAgence(2L).nom("AutoLoc Centre").ville("Sfax").build();
        AgenceServiceImpl service = new AgenceServiceImpl(fakeAgenceRepository(List.of(tunis, sfax)));

        List<Agence> result = service.rechercherParVille("Tunis");

        assertEquals(1, result.size());
        assertEquals("AutoLoc Lac", result.get(0).getNom());
    }

    @Test
    void rechercherParNomTerminantPar_returnsMatchingAgences() {
        Agence a1 = Agence.builder().idAgence(1L).nom("AutoLoc Nord").ville("Tunis").build();
        Agence a2 = Agence.builder().idAgence(2L).nom("AutoLoc Sud").ville("Sfax").build();
        AgenceServiceImpl service = new AgenceServiceImpl(fakeAgenceRepository(List.of(a1, a2)));

        List<Agence> result = service.rechercherParNomTerminantPar("Nord");

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getIdAgence());
    }
}
