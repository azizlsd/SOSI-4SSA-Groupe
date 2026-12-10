package com.sosi.treatments.controller;
import com.sosi.treatments.entity.*;import com.sosi.treatments.service.TraitementService;import jakarta.validation.Valid;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/traitements")
public class TraitementController {
    private final TraitementService service;public TraitementController(TraitementService service){this.service=service;}
    @GetMapping public List<Traitement> all(){return service.findAll();}
    @GetMapping("/{id}") public Traitement get(@PathVariable Long id){return service.findById(id);}
    @GetMapping("/user/{userId}") public List<Traitement> user(@PathVariable String userId){return service.findByUser(userId);}
    @GetMapping("/user/{userId}/actifs") public List<Traitement> active(@PathVariable String userId){return service.findActiveByUser(userId);}
    @GetMapping("/{id}/progression") public Map<String,Object> progress(@PathVariable Long id){return service.progress(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Traitement create(@Valid @RequestBody Traitement t){return service.save(t);}
    @PutMapping("/{id}") public Traitement update(@PathVariable Long id,@Valid @RequestBody Traitement t){return service.update(id,t);}
    @PatchMapping("/{id}/statut") public Traitement status(@PathVariable Long id,@RequestBody Map<String,String> body){try{return service.changeStatus(id,StatutTraitement.valueOf(body.getOrDefault("statut", "").toUpperCase(Locale.ROOT)));}catch(RuntimeException e){throw new IllegalArgumentException("statut must be EN_COURS, TERMINE or ANNULE");}}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
}
