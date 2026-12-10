package com.sosi.treatments.repository;
import com.sosi.treatments.entity.Medicament;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MedicamentRepository extends JpaRepository<Medicament,Long> {
    List<Medicament> findByNomContainingIgnoreCase(String nom);
    List<Medicament> findByCategorieContainingIgnoreCase(String categorie);
}
