package com.sosi.aidedon.repository;

import com.sosi.aidedon.entity.CentreDon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CentreDonRepository extends JpaRepository<CentreDon, Long> {

    List<CentreDon> findByRegionIgnoreCase(String region);

    List<CentreDon> findByLatitudeIsNotNullAndLongitudeIsNotNull();
}
