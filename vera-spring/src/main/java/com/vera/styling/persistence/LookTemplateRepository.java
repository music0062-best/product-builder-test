package com.vera.styling.persistence;

import com.vera.styling.domain.Gender;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LookTemplateRepository extends JpaRepository<LookTemplateEntity, Long> {

    List<LookTemplateEntity> findByGenderAndActiveTrueOrderByLookIndex(Gender gender);
}
