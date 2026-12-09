package com.sosi.aidedon.service;

import com.sosi.aidedon.dto.CentreDonDtos.CentreDonRequest;
import com.sosi.aidedon.dto.CentreDonDtos.CentreDonResponse;
import com.sosi.aidedon.entity.CentreDon;
import com.sosi.aidedon.exception.ResourceNotFoundException;
import com.sosi.aidedon.repository.CentreDonRepository;
import com.sosi.aidedon.util.GeoUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class CentreDonService {

    private final CentreDonRepository repository;

    public CentreDonService(CentreDonRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CentreDonResponse> lister(String region) {
        List<CentreDon> centres = (region == null || region.isBlank())
                ? repository.findAll()
                : repository.findByRegionIgnoreCase(region.trim());
        return centres.stream().map(CentreDonResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CentreDonResponse parId(Long id) {
        return CentreDonResponse.from(trouver(id));
    }

    /** Centres triés du plus proche au plus éloigné, dans un rayon donné (km). */
    @Transactional(readOnly = true)
    public List<CentreDonResponse> proches(double lat, double lon, double rayonKm) {
        return repository.findByLatitudeIsNotNullAndLongitudeIsNotNull().stream()
                .map(c -> CentreDonResponse.from(c,
                        GeoUtils.arrondir(GeoUtils.distanceKm(lat, lon, c.getLatitude(), c.getLongitude()))))
                .filter(r -> r.distanceKm() <= rayonKm)
                .sorted(Comparator.comparingDouble(CentreDonResponse::distanceKm))
                .toList();
    }

    public CentreDonResponse creer(CentreDonRequest req) {
        CentreDon c = new CentreDon();
        appliquer(c, req);
        return CentreDonResponse.from(repository.save(c));
    }

    public CentreDonResponse modifier(Long id, CentreDonRequest req) {
        CentreDon c = trouver(id);
        appliquer(c, req);
        return CentreDonResponse.from(c);
    }

    public void supprimer(Long id) {
        repository.delete(trouver(id));
    }

    CentreDon trouver(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Centre de don", id));
    }

    private void appliquer(CentreDon c, CentreDonRequest req) {
        c.setNom(req.nom().trim());
        c.setAdresse(req.adresse());
        c.setRegion(req.region().trim());
        c.setTelephone(req.telephone());
        c.setHoraire(req.horaire());
        c.setLatitude(req.latitude());
        c.setLongitude(req.longitude());
    }
}
