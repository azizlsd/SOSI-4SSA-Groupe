package com.sosi.bienetre.service;

import com.sosi.bienetre.client.UserClient;
import com.sosi.bienetre.client.UserDto;
import com.sosi.bienetre.dto.QuestionnaireRequest;
import com.sosi.bienetre.entity.StressPrediction;
import com.sosi.bienetre.entity.UserWellbeingData;
import com.sosi.bienetre.entity.enums.Gender;
import com.sosi.bienetre.entity.enums.StressType;
import com.sosi.bienetre.exception.ResourceNotFoundException;
import com.sosi.bienetre.messaging.BienEtreEventPublisher;
import com.sosi.bienetre.messaging.RecommandationEvent;
import com.sosi.bienetre.repository.StressPredictionRepository;
import com.sosi.bienetre.repository.UserWellbeingDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests du service avec Mockito : la base, RabbitMQ et le User Service sont remplacés par des mocks. */
@ExtendWith(MockitoExtension.class)
class BienEtreServiceTest {

    @Mock
    UserWellbeingDataRepository questionnaireRepository;
    @Mock
    StressPredictionRepository predictionRepository;
    @Mock
    UserClient userClient;
    @Mock
    BienEtreEventPublisher publisher;

    BienEtreService service;

    @BeforeEach
    void setUp() {
        service = new BienEtreService(questionnaireRepository, predictionRepository, new StressPredictor(),
                userClient, publisher);
        lenient().when(questionnaireRepository.save(any(UserWellbeingData.class))).thenAnswer(inv -> {
            UserWellbeingData d = inv.getArgument(0);
            d.setId(10L);
            return d;
        });
        lenient().when(predictionRepository.save(any(StressPrediction.class))).thenAnswer(inv -> {
            StressPrediction p = inv.getArgument(0);
            p.setId(20L);
            return p;
        });
    }

    static QuestionnaireRequest demande(Gender g, Integer age, int note) {
        return new QuestionnaireRequest(g, age, note, note, note, note, note, note, note, note, note, note,
                note, note, note, note, note, note, 5, note);
    }

    @Test
    void soumettreEnregistreEtPublieUneAlerteEnCasDeDetresse() {
        var res = service.soumettre("u1", demande(Gender.FEMME, 21, 5));

        assertThat(res.predictedStressType()).isEqualTo(StressType.DISTRESS);
        assertThat(res.id()).isEqualTo(20L);
        ArgumentCaptor<RecommandationEvent> captor = ArgumentCaptor.forClass(RecommandationEvent.class);
        verify(publisher).publierRecommandation(captor.capture());
        assertThat(captor.getValue().alerte()).isTrue();
        assertThat(captor.getValue().userId()).isEqualTo("u1");
        verifyNoInteractions(userClient); // âge et sexe déjà fournis : pas d'appel Feign
    }

    @Test
    void ageEtSexeManquantsSontDemandesAuUserService() {
        when(userClient.getUserByKeycloakId("u1")).thenReturn(new UserDto(1L, "Ben Ali", "Sara", 22, "F"));

        service.soumettre("u1", demande(null, null, 1));

        ArgumentCaptor<UserWellbeingData> captor = ArgumentCaptor.forClass(UserWellbeingData.class);
        verify(questionnaireRepository).save(captor.capture());
        assertThat(captor.getValue().getAge()).isEqualTo(22);
        assertThat(captor.getValue().getGender()).isEqualTo(Gender.FEMME);
    }

    @Test
    void userServiceEnPanneNEmpechePasLAnalyse() {
        when(userClient.getUserByKeycloakId("u1")).thenThrow(new RuntimeException("timeout"));

        var res = service.soumettre("u1", demande(null, null, 1));

        assertThat(res.predictedStressType()).isEqualTo(StressType.NO_STRESS);
    }

    @Test
    void unUtilisateurNePeutPasVoirLAnalyseDUnAutre() {
        StressPrediction p = new StressPrediction();
        p.setUserId("autre");
        when(predictionRepository.findById(5L)).thenReturn(Optional.of(p));

        assertThatThrownBy(() -> service.detail(5L, "u1", false)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void tendance() {
        assertThat(BienEtreService.tendance(-12)).isEqualTo("EN_BAISSE");
        assertThat(BienEtreService.tendance(8)).isEqualTo("EN_HAUSSE");
        assertThat(BienEtreService.tendance(2)).isEqualTo("STABLE");
    }

    @Test
    void conversionDuSexe() {
        assertThat(BienEtreService.convertirSexe("Femme")).isEqualTo(Gender.FEMME);
        assertThat(BienEtreService.convertirSexe("M")).isEqualTo(Gender.HOMME);
        assertThat(BienEtreService.convertirSexe(null)).isNull();
    }
}
