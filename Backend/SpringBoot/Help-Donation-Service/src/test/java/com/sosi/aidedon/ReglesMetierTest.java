package com.sosi.aidedon;

import com.sosi.aidedon.entity.enums.GroupeSanguin;
import com.sosi.aidedon.entity.enums.StatutUrgence;
import com.sosi.aidedon.util.GeoUtils;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Tests unitaires des règles métier pures (aucune base ni RabbitMQ nécessaire). */
class ReglesMetierTest {

    @Test
    void oNegatifEstDonneurUniversel() {
        for (GroupeSanguin receveur : GroupeSanguin.values()) {
            assertThat(GroupeSanguin.O_NEG.peutDonnerA(receveur)).isTrue();
        }
    }

    @Test
    void abPositifEstReceveurUniversel() {
        assertThat(GroupeSanguin.AB_POS.donneursCompatibles()).containsExactlyInAnyOrder(GroupeSanguin.values());
    }

    @Test
    void aPositifNePeutPasDonnerAONegatif() {
        assertThat(GroupeSanguin.A_POS.peutDonnerA(GroupeSanguin.O_NEG)).isFalse();
        assertThat(GroupeSanguin.O_NEG.donneursCompatibles()).containsExactly(GroupeSanguin.O_NEG);
    }

    @Test
    void transitionsStatutUrgence() {
        assertThat(StatutUrgence.EN_ATTENTE.peutPasserA(StatutUrgence.EN_COURS)).isTrue();
        assertThat(StatutUrgence.EN_COURS.peutPasserA(StatutUrgence.TRAITEE)).isTrue();
        assertThat(StatutUrgence.TRAITEE.peutPasserA(StatutUrgence.EN_COURS)).isFalse();
        assertThat(StatutUrgence.ANNULEE.peutPasserA(StatutUrgence.EN_ATTENTE)).isFalse();
    }

    @Test
    void distanceTunisSfaxEnviron230Km() {
        double d = GeoUtils.distanceKm(36.8065, 10.1815, 34.7406, 10.7603);
        assertThat(d).isBetween(225.0, 240.0);
    }

    @Test
    void distanceNulleSurLeMemePoint() {
        assertThat(GeoUtils.distanceKm(36.8, 10.18, 36.8, 10.18)).isZero();
    }

    @Test
    void lienCarte() {
        assertThat(GeoUtils.lienCarte(36.8, 10.18)).isEqualTo("https://www.google.com/maps?q=36.8,10.18");
        assertThat(GeoUtils.lienCarte(null, 10.18)).isNull();
    }
}
