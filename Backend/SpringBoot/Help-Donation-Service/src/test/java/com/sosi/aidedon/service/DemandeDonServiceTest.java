package com.sosi.aidedon.service;

import com.sosi.aidedon.dto.DemandeDonDtos.DemandeDonRequest;
import com.sosi.aidedon.entity.DemandeDon;
import com.sosi.aidedon.entity.Donneur;
import com.sosi.aidedon.entity.enums.GroupeSanguin;
import com.sosi.aidedon.entity.enums.NiveauUrgence;
import com.sosi.aidedon.entity.enums.StatutDemande;
import com.sosi.aidedon.entity.enums.TypeDemande;
import com.sosi.aidedon.exception.BusinessException;
import com.sosi.aidedon.messaging.AideDonEventPublisher;
import com.sosi.aidedon.messaging.DemandeDonEvent;
import com.sosi.aidedon.repository.DemandeDonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DemandeDonServiceTest {

    @Mock
    DemandeDonRepository repository;
    @Mock
    CentreDonService centreService;
    @Mock
    DonneurService donneurService;
    @Mock
    AideDonEventPublisher publisher;

    @InjectMocks
    DemandeDonService service;

    @Test
    void demandeDeSangSansGroupeRefusee() {
        DemandeDonRequest req = new DemandeDonRequest(TypeDemande.SANG, "Tunis", null, null, NiveauUrgence.ELEVE, null);
        assertThatThrownBy(() -> service.creer("u1", req)).isInstanceOf(BusinessException.class);
        verifyNoInteractions(publisher);
    }

    @Test
    void demandeOrganeSansTypeRefusee() {
        DemandeDonRequest req = new DemandeDonRequest(TypeDemande.ORGANE, "Tunis", " ", null, NiveauUrgence.CRITIQUE, null);
        assertThatThrownBy(() -> service.creer("u1", req)).isInstanceOf(BusinessException.class);
    }

    @Test
    void creationPublieUnEvenementAvecLesDonneursCompatibles() {
        when(repository.save(any(DemandeDon.class))).thenAnswer(inv -> {
            DemandeDon d = inv.getArgument(0);
            d.setIdDemande(42L);
            return d;
        });
        Donneur sami = Donneur.builder().idDonneur(1L).nom("Ben Ali").prenom("Sami")
                .telephone("+216 20 000 000").groupeSanguin(GroupeSanguin.O_NEG).build();
        when(donneurService.donneursSangCompatibles(GroupeSanguin.A_POS, "Tunis")).thenReturn(List.of(sami));

        var res = service.creer("u1",
                new DemandeDonRequest(TypeDemande.SANG, "Tunis", null, GroupeSanguin.A_POS, NiveauUrgence.CRITIQUE, null));

        assertThat(res.idDemande()).isEqualTo(42L);
        assertThat(res.statut()).isEqualTo(StatutDemande.OUVERTE);

        ArgumentCaptor<DemandeDonEvent> captor = ArgumentCaptor.forClass(DemandeDonEvent.class);
        verify(publisher).publierDemandeDon(captor.capture());
        assertThat(captor.getValue().type()).isEqualTo("DEMANDE_CREEE");
        assertThat(captor.getValue().donneursCibles()).hasSize(1);
        assertThat(captor.getValue().donneursCibles().get(0).groupeSanguin()).isEqualTo("O-");
    }
}
