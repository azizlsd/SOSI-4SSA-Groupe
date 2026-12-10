package com.sosi.treatments.repository;
import com.sosi.treatments.entity.Rappel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RappelRepository extends JpaRepository<Rappel,Long> {
    List<Rappel> findByTraitementUserId(String userId);
}
