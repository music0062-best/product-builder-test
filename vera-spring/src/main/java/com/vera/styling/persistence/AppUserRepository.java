package com.vera.styling.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUserEntity, Long> {

    Optional<AppUserEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    List<AppUserEntity> findTop5ByDisplayNameOrderByCreatedAtAsc(String displayName);
}
