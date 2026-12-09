package com.esprit.microservice.cycle_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "${clients.aide.name:aide-don-service}")
public interface AideDonClient {

    @GetMapping("/api/aide-don/centres")
    List<Map<String, Object>> listerCentres();

    @GetMapping("/api/aide-don/centres/{id}")
    Map<String, Object> detailCentre(@PathVariable("id") Long id);

    @GetMapping("/api/aide-don/centres")
    List<Map<String, Object>> centresParRegion(@RequestParam("region") String region);
}