package com.sosi.treatments.service;
import com.sosi.treatments.entity.Medicament;
import com.sosi.treatments.exception.ResourceNotFoundException;
import com.sosi.treatments.repository.MedicamentRepository;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class MedicamentService {
    private final MedicamentRepository repository;
    public MedicamentService(MedicamentRepository repository){this.repository=repository;}
    public List<Medicament> findAll(){return repository.findAll();}
    public Medicament findById(Long id){return repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Medicament " + id + " not found"));}
    public Medicament save(Medicament value){value.setIdMed(null);return repository.save(value);}
    public Medicament update(Long id,Medicament value){Medicament current=findById(id);current.setNom(value.getNom());current.setDescription(value.getDescription());current.setDosage(value.getDosage());current.setForme(value.getForme());current.setCategorie(value.getCategorie());return repository.save(current);}
    public void delete(Long id){repository.delete(findById(id));}
    public List<Medicament> search(String nom,String categorie){if(nom!=null&&!nom.isBlank())return repository.findByNomContainingIgnoreCase(nom);if(categorie!=null&&!categorie.isBlank())return repository.findByCategorieContainingIgnoreCase(categorie);return findAll();}
}
