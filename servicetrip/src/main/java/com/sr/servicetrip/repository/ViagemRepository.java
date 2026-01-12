package com.sr.servicetrip.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sr.servicetrip.model.Viagem;

import java.util.List;
import java.util.UUID;

public interface ViagemRepository extends JpaRepository<Viagem, UUID> {
  List<Viagem> findByRotaId(UUID rotaId);

  List<Viagem> findByDataInicioIsNotNullAndDataFimIsNull();
}
