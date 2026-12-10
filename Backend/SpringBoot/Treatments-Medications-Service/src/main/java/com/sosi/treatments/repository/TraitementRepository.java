package com.sosi.treatments.repository;
import com.sosi.treatments.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface TraitementRepository extends JpaRepository<Traitement,Long> {
    List<Traitement> findByUserId(String userId);
    List<Traitement> findByUserIdAndStatut(String userId, StatutTraitement statut);
    List<Traitement> findByUserIdAndStatutAndDateFinGreaterThanEqual(String userId, StatutTraitement statut, LocalDate date);
}
