package com.sr.servicetrip.dto;

import java.time.Instant;
import java.util.UUID;

import com.sr.servicetrip.model.Viagem;

public record ViagemResponseDTO(
    UUID id,
    UUID rotaId,
    String veiculoRef,
    Instant dataInicio,
    Instant dataFim,
    Integer tempoRealTotal) {

  public static ViagemResponseDTO fromEntity(Viagem viagem) {
    return new ViagemResponseDTO(
        viagem.getId(),
        viagem.getRotaId(),
        viagem.getVeiculoRef(),
        viagem.getDataInicio(),
        viagem.getDataFim(),
        viagem.getTempoRealTotal());
  }
}
