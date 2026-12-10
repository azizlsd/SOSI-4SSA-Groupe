package com.sosi.treatments.service;
import com.sosi.treatments.entity.*;import com.sosi.treatments.exception.ResourceNotFoundException;import com.sosi.treatments.repository.*;import org.springframework.stereotype.Service;import java.time.*;import java.util.*;
@Service
public class RappelService {
    private final RappelRepository repository;private final TraitementRepository traitements;private final EventPublisher publisher;
    public RappelService(RappelRepository repository,TraitementRepository traitements,EventPublisher publisher){this.repository=repository;this.traitements=traitements;this.publisher=publisher;}
    public List<Rappel> findAll(){return repository.findAll();}
    public Rappel findById(Long id){return repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Rappel " + id + " not found"));}
    public Rappel save(Rappel r){r.setIdRappel(null);attachTreatment(r);Rappel saved=repository.save(r);if(saved.isActif())publisher.publish(saved);return saved;}
    public Rappel update(Long id,Rappel value){Rappel current=findById(id);if(value.getTraitement()!=null)current.setTraitement(value.getTraitement());current.setHeurePrise(value.getHeurePrise());current.setJours(value.getJours());current.setActif(value.isActif());attachTreatment(current);Rappel saved=repository.save(current);if(saved.isActif())publisher.publish(saved);return saved;}
    public Rappel toggle(Long id){Rappel r=findById(id);r.setActif(!r.isActif());Rappel saved=repository.save(r);if(saved.isActif())publisher.publish(saved);return saved;}
    public void delete(Long id){repository.delete(findById(id));}
    public List<Rappel> todayForUser(String userId){String today=LocalDate.now().getDayOfWeek().name();return repository.findByTraitementUserId(userId).stream().filter(Rappel::isActif).filter(r->{Traitement t=r.getTraitement();boolean inRange=(t.getDateDebut()==null||!t.getDateDebut().isAfter(LocalDate.now()))&&(t.getDateFin()==null||!t.getDateFin().isBefore(LocalDate.now()));String days=r.getJours();boolean dayMatches=days==null||days.isBlank()||Arrays.stream(days.split("[,;\\s]+")).anyMatch(d->d.equalsIgnoreCase(today)||d.equalsIgnoreCase(today.substring(0,3))||d.equalsIgnoreCase(Integer.toString(LocalDate.now().getDayOfWeek().getValue())));return inRange&&dayMatches;}).toList();}
    private void attachTreatment(Rappel r){if(r.getTraitement()==null||r.getTraitement().getIdTraitement()==null)throw new IllegalArgumentException("traitement with idTraitement is required");r.setTraitement(traitements.findById(r.getTraitement().getIdTraitement()).orElseThrow(()->new ResourceNotFoundException("Traitement not found")));}
}
