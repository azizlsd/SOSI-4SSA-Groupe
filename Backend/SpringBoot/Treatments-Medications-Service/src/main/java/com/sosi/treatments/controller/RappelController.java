package com.sosi.treatments.controller;
import com.sosi.treatments.entity.Rappel;import com.sosi.treatments.service.RappelService;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/rappels")
public class RappelController {
    private final RappelService service;public RappelController(RappelService service){this.service=service;}
    @GetMapping public List<Rappel> all(){return service.findAll();}
    @GetMapping("/{id}") public Rappel get(@PathVariable Long id){return service.findById(id);}
    @GetMapping("/user/{userId}/aujourd-hui") public List<Rappel> today(@PathVariable String userId){return service.todayForUser(userId);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Rappel create(@RequestBody Rappel r){return service.save(r);}
    @PutMapping("/{id}") public Rappel update(@PathVariable Long id,@RequestBody Rappel r){return service.update(id,r);}
    @PatchMapping("/{id}/toggle") public Rappel toggle(@PathVariable Long id){return service.toggle(id);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
}
