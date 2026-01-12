package com.sr.servicetrip.dto;

import java.time.Instant;
import java.util.UUID;

import com.sr.servicetrip.model.Visitas;

public record VisitaResponseDTO(
    UUID id,
    UUID viagemId,
    UUID rotaWaypointId,
    Instant etaReal) {

  public static VisitaResponseDTO fromEntity(Visitas visita) {
    return new VisitaResponseDTO(
        visita.getId(),
        viagemId(visita),
        visita.getRotaWaypointId(),
        visita.getEtaReal());
  }

  // Helper to handle lazy loading or null check if needed, though simple getter
  // is likely fine if lazy fetching isn't issue or if we assume id is present
  private static UUID viagemId(Visitas visita) {
    return visita.getViagem() != null ? visita.getViagem().getId() : null;
  }
}
