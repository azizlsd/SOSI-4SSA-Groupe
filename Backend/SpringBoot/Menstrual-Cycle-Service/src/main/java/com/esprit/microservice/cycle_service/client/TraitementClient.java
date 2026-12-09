package com.esprit.microservice.cycle_service.client;

import com.esprit.microservice.cycle_service.dto.TraitementDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "${clients.traitements.name:treatments-medications-service}")
public interface TraitementClient {

    @GetMapping("/api/traitements")
    List<TraitementDto> parSymptome(@RequestParam("symptome") String symptome);
}