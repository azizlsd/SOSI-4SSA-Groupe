package com.sosi.aidedon.service;

import com.sosi.aidedon.dto.DonneurDtos.DonneurRequest;
import com.sosi.aidedon.entity.Donneur;
import com.sosi.aidedon.entity.enums.GroupeSanguin;
import com.sosi.aidedon.exception.BusinessException;
import com.sosi.aidedon.repository.DonneurRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DonneurServiceTest {

    @Mock
    DonneurRepository repository;

    @InjectMocks
    DonneurService service;

    @Test
    void eligibleSiJamaisDonne() {
        Donneur d = Donneur.builder().build();
        assertThat(DonneurService.estEligible(d, LocalDate.now())).isTrue();
    }

    @Test
    void nonEligibleSiDonIlYA10Jours() {
        Donneur d = Donneur.builder().dateDernierDon(LocalDate.now().minusDays(10)).build();
        assertThat(DonneurService.estEligible(d, LocalDate.now())).isFalse();
    }

    @Test
    void eligibleApres56Jours() {
        Donneur d = Donneur.builder().dateDernierDon(LocalDate.now().minusDays(56)).build();
        assertThat(DonneurService.estEligible(d, LocalDate.now())).isTrue();
    }

    @Test
    void inscriptionEnDoubleRefusee() {
        when(repository.existsByUserId("u1")).thenReturn(true);
        DonneurRequest req = new DonneurRequest("Ben", "Ons", 22, "+216 20 000 000",
                GroupeSanguin.A_POS, "Tunis", false, true, null);

        assertThatThrownBy(() -> service.inscrire("u1", req)).isInstanceOf(BusinessException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void enregistrerDonTropRecentRefuse() {
        Donneur d = Donneur.builder().userId("u1").dateDernierDon(LocalDate.now().minusDays(5)).build();
        when(repository.findByUserId("u1")).thenReturn(Optional.of(d));

        assertThatThrownBy(() -> service.enregistrerDon("u1")).isInstanceOf(BusinessException.class);
    }

    @Test
    void compatiblesExclutLesDonneursNonEligibles() {
        Donneur eligible = Donneur.builder().nom("A").prenom("a").groupeSanguin(GroupeSanguin.O_NEG).build();
        Donneur recent = Donneur.builder().nom("B").prenom("b").groupeSanguin(GroupeSanguin.O_NEG)
                .dateDernierDon(LocalDate.now().minusDays(3)).build();
        when(repository.findDonneursSangCompatibles(anyCollection(), eq("Tunis")))
                .thenReturn(List.of(eligible, recent));

        assertThat(service.donneursSangCompatibles(GroupeSanguin.A_POS, "Tunis")).containsExactly(eligible);
    }
}
