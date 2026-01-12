package com.sr.servicetrip.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sr.servicetrip.model.Alertas;
import com.sr.servicetrip.model.enums.AlertaTipo;

import java.util.UUID;

public interface AlertasRepository extends JpaRepository<Alertas, UUID> {
  boolean existsByVisitaIdAndTipo(UUID visitaId, AlertaTipo tipo);
}
