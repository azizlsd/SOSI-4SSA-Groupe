package com.sosi.treatments.controller;
import com.sosi.treatments.entity.Medicament;import com.sosi.treatments.service.MedicamentService;import jakarta.validation.Valid;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/medicaments")
public class MedicamentController {
    private final MedicamentService service;public MedicamentController(MedicamentService service){this.service=service;}
    @GetMapping public List<Medicament> all(@RequestParam(required=false) String nom,@RequestParam(required=false) String categorie){return service.search(nom,categorie);}
    @GetMapping("/{id}") public Medicament get(@PathVariable Long id){return service.findById(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Medicament create(@Valid @RequestBody Medicament m){return service.save(m);}
    @PutMapping("/{id}") public Medicament update(@PathVariable Long id,@Valid @RequestBody Medicament m){return service.update(id,m);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
}
