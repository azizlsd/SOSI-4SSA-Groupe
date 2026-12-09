package com.sosi.bienetre.repository;

import com.sosi.bienetre.entity.UserWellbeingData;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserWellbeingDataRepository extends JpaRepository<UserWellbeingData, Long> {

    List<UserWellbeingData> findByUserIdOrderByCreatedAtDesc(String userId);
}
