package com.sosi.aidedon.repository;

import com.sosi.aidedon.entity.ContactUrgence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContactUrgenceRepository extends JpaRepository<ContactUrgence, Long> {

    List<ContactUrgence> findByUserId(String userId);

    Optional<ContactUrgence> findByIdContactAndUserId(Long idContact, String userId);

    long countByUserId(String userId);
}
