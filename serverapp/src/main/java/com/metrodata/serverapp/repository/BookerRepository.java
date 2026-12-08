package com.metrodata.serverapp.repository;

import com.metrodata.serverapp.entity.Booker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BookerRepository extends JpaRepository<Booker, UUID> {

    Optional<Booker> findByEmailIgnoreCase(String email);
}
