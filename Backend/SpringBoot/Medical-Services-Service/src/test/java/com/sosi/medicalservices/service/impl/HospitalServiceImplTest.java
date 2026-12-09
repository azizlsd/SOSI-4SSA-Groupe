package com.sosi.medicalservices.service.impl;

import com.sosi.medicalservices.dto.HospitalRequest;
import com.sosi.medicalservices.entity.Hospital;
import com.sosi.medicalservices.repository.HospitalRepository;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Proxy;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HospitalServiceImplTest {
    @Test
    void filtersByNameAndEmergencyAvailability() {
        HospitalRepository repository = repository(List.of(
                new Hospital("Hôpital Central", "Dakar", "221 00 00 00", true),
                new Hospital("Clinique Nord", "Thiès", null, false)));

        var result = new HospitalServiceImpl(repository).findAll("central", true);

        assertEquals(1, result.size());
        assertEquals("Hôpital Central", result.get(0).nom());
    }

    @Test
    void trimsHospitalFieldsOnCreate() {
        HospitalRequest request = new HospitalRequest("  Clinique  ", " Dakar ", " 12345678 ", false);
        var result = new HospitalServiceImpl(repository(List.of())).create(request);

        assertEquals("Clinique", result.nom());
        assertEquals("Dakar", result.adresse());
    }

    private HospitalRepository repository(List<Hospital> hospitals) {
        return (HospitalRepository) Proxy.newProxyInstance(HospitalRepository.class.getClassLoader(),
                new Class<?>[]{HospitalRepository.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "findAll" -> hospitals;
                    case "save" -> args[0];
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }
}
