package com.sr.servicetrip.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Query;

import com.sr.servicetrip.model.Visitas;

import java.util.List;
import java.util.UUID;

public interface VisitasRepository extends JpaRepository<Visitas, UUID> {
  boolean existsByViagemIdAndRotaWaypointId(UUID viagemId, UUID rotaWaypointId);

  List<Visitas> findByViagemIdOrderByDataCriacaoAsc(UUID viagemId);

  @Query("""
      select v from Visitas v
      where v.etaReal is not null
      and (v.alertaAtrasoEnviado is null or v.alertaAtrasoEnviado = false)
      """)
  List<Visitas> buscarVisitasElegiveisParaAlerta();
}
