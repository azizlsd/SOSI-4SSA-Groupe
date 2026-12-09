package com.sosi.aidedon.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.sosi.aidedon.entity.CentreDon;
import com.sosi.aidedon.entity.Donneur;
import com.sosi.aidedon.entity.enums.GroupeSanguin;
import com.sosi.aidedon.repository.CentreDonRepository;
import com.sosi.aidedon.repository.DonneurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Données de démonstration insérées au premier démarrage (base vide).
 * Désactivable avec sosi.demo-data=false.
 * Les coordonnées sont approximatives (centre des villes) : à remplacer par les vraies adresses.
 */
@Component
@ConditionalOnProperty(name = "sosi.demo-data", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CentreDonRepository centreRepository;
    private final DonneurRepository donneurRepository;

    public DataInitializer(CentreDonRepository centreRepository, DonneurRepository donneurRepository) {
        this.centreRepository = centreRepository;
        this.donneurRepository = donneurRepository;
    }

    @Override
    public void run(String... args) {
        if (centreRepository.count() == 0) {
            centreRepository.saveAll(List.of(
                    centre("Centre de transfusion sanguine - Tunis", "Tunis", 36.8065, 10.1815),
                    centre("Centre de transfusion sanguine - Sfax", "Sfax", 34.7406, 10.7603),
                    centre("Centre de transfusion sanguine - Sousse", "Sousse", 35.8256, 10.6084),
                    centre("Centre de transfusion sanguine - Monastir", "Monastir", 35.7643, 10.8113),
                    centre("Centre de transfusion sanguine - Ariana", "Ariana", 36.8625, 10.1956)
            ));
            log.info("Données de démo : 5 centres de don ajoutés");
        }
        if (donneurRepository.count() == 0) {
            donneurRepository.saveAll(List.of(
                    donneur("Ben Ali", "Sami", 30, GroupeSanguin.O_NEG, "Tunis", true),
                    donneur("Trabelsi", "Amira", 25, GroupeSanguin.A_POS, "Tunis", false),
                    donneur("Gharbi", "Youssef", 41, GroupeSanguin.B_POS, "Sfax", true),
                    donneur("Mansouri", "Lina", 28, GroupeSanguin.O_POS, "Sousse", false),
                    donneur("Jaziri", "Karim", 35, GroupeSanguin.AB_POS, "Tunis", false)
            ));
            log.info("Données de démo : 5 donneurs ajoutés");
        }
    }

    private CentreDon centre(String nom, String region, double lat, double lon) {
        return CentreDon.builder()
                .nom(nom)
                .adresse(region + " (adresse à compléter)")
                .region(region)
                .telephone("+216 00 000 000")
                .horaire("Lun-Sam 08:00-14:00")
                .latitude(lat)
                .longitude(lon)
                .build();
    }

    private Donneur donneur(String nom, String prenom, int age, GroupeSanguin g, String region, boolean organe) {
        return Donneur.builder()
                .nom(nom)
                .prenom(prenom)
                .age(age)
                .telephone("+216 20 000 000")
                .groupeSanguin(g)
                .region(region)
                .donneurOrgane(organe)
                .disponible(true)
                .build();
    }
}
