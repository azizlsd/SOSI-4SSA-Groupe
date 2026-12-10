package com.sosi.treatments.service;
import com.sosi.treatments.client.UserClient;
import com.sosi.treatments.entity.*;
import com.sosi.treatments.exception.ResourceNotFoundException;
import com.sosi.treatments.repository.*;
import org.slf4j.Logger;import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDate;import java.util.*;
@Service
public class TraitementService {
    private static final Logger log=LoggerFactory.getLogger(TraitementService.class);
    private final TraitementRepository repository; private final MedicamentRepository medicaments; private final UserClient userClient;
    public TraitementService(TraitementRepository repository,MedicamentRepository medicaments,UserClient userClient){this.repository=repository;this.medicaments=medicaments;this.userClient=userClient;}
    public List<Traitement> findAll(){return repository.findAll();}
    public Traitement findById(Long id){return repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Traitement " + id + " not found"));}
    public List<Traitement> findByUser(String userId){return repository.findByUserId(userId);}
    public List<Traitement> findActiveByUser(String userId){return repository.findByUserIdAndStatutAndDateFinGreaterThanEqual(userId,StatutTraitement.EN_COURS,LocalDate.now());}
    public Traitement save(Traitement value){value.setIdTraitement(null);validateDates(value);if(value.getMedicament()!=null&&value.getMedicament().getIdMed()!=null)value.setMedicament(medicaments.findById(value.getMedicament().getIdMed()).orElseThrow(()->new ResourceNotFoundException("Medicament not found")));if(value.getStatut()==null)value.setStatut(StatutTraitement.EN_COURS);try{userClient.getUser(value.getUserId());}catch(Exception e){log.info("User service unavailable; creating treatment in standalone mode: {}",e.getMessage());}return repository.save(value);}
    public Traitement update(Long id,Traitement value){Traitement current=findById(id);if(value.getUserId()!=null)current.setUserId(value.getUserId());if(value.getMedecinId()!=null)current.setMedecinId(value.getMedecinId());if(value.getMedicament()!=null){Long mid=value.getMedicament().getIdMed();current.setMedicament(medicaments.findById(mid).orElseThrow(()->new ResourceNotFoundException("Medicament not found")));}current.setDateDebut(value.getDateDebut());current.setDateFin(value.getDateFin());current.setQuantite(value.getQuantite());if(value.getStatut()!=null)current.setStatut(value.getStatut());current.setInstructions(value.getInstructions());validateDates(current);return repository.save(current);}
    public Traitement changeStatus(Long id,StatutTraitement statut){if(statut==null)throw new IllegalArgumentException("statut is required");Traitement t=findById(id);t.setStatut(statut);return repository.save(t);}
    public void delete(Long id){repository.delete(findById(id));}
    public Map<String,Object> progress(Long id){Traitement t=findById(id);long total=t.getDateDebut()==null||t.getDateFin()==null?0:Math.max(0,java.time.temporal.ChronoUnit.DAYS.between(t.getDateDebut(),t.getDateFin())+1);long elapsed=t.getDateDebut()==null?0:Math.max(0,java.time.temporal.ChronoUnit.DAYS.between(t.getDateDebut(),LocalDate.now())+1);int percent=total==0?0:(int)Math.min(100,(elapsed*100)/total);return Map.of("idTraitement",id,"joursTotaux",total,"joursEcoules",Math.min(total,elapsed),"progressionPourcent",percent,"statut",t.getStatut());}
    private void validateDates(Traitement t){if(t.getDateDebut()!=null&&t.getDateFin()!=null&&t.getDateFin().isBefore(t.getDateDebut()))throw new IllegalArgumentException("dateFin must not be before dateDebut");}
}
