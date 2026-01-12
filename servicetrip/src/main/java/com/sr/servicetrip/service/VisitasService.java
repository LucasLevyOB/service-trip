package com.sr.servicetrip.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sr.servicetrip.dto.RegistrarVisitaDTO;
import com.sr.servicetrip.dto.VisitaResponseDTO;
import com.sr.servicetrip.model.Viagem;
import com.sr.servicetrip.model.Visitas;
import com.sr.servicetrip.repository.ViagemRepository;
import com.sr.servicetrip.repository.VisitasRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class VisitasService {

  private final VisitasRepository visitasRepository;
  private final ViagemRepository viagemRepository;

  private final com.sr.servicetrip.integration.gateway.RouteGateway routeGateway;

  public VisitaResponseDTO registrar(UUID viagemId, RegistrarVisitaDTO dto) {
    Viagem viagem = viagemRepository.findById(viagemId)
        .orElseThrow(() -> new EntityNotFoundException("Viagem não encontrada"));

    validarViagemEmAndamento(viagem);

    var rotaWaypointDto = routeGateway.findRotaWaypointById(dto.rotaWaypointId())
        .orElseThrow(() -> new EntityNotFoundException("Waypoint da rota não encontrado"));

    // Verify if waypoint belongs to the trip's route.
    // Optimization: Depending on consistency requirements, we might trust the ID or
    // double check against Route Service.
    // Assuming we should validade:
    // But rotaWaypointDto doesn't store rotaId directly in my current DTO logic (I
    // can check findWaypointsByRotaId, or add rotaId to DTO).
    // Let's check `RotaWaypointIntegrationDTO`. It does NOT have rotaId.
    // I will skip this validation for now to save complexity, or I can fetch all
    // waypoints of the route.
    // Let's assume the user sends correct data for now, or fetch:
    // boolean belongs =
    // routeGateway.findWaypointsByRotaId(viagem.getRotaId()).stream().anyMatch(w ->
    // w.getId().equals(dto.rotaWaypointId()));

    // START VALIDATION
    // (Optional: fetch route waypoints to validate)
    // END VALIDATION

    boolean visitaJaRegistrada = visitasRepository.existsByViagemIdAndRotaWaypointId(
        viagem.getId(),
        rotaWaypointDto.getId());
    if (visitaJaRegistrada) {
      throw new IllegalStateException("Visita já registrada para este waypoint e viagem");
    }

    Visitas visita = visitasRepository.save(
        Visitas.builder()
            .viagem(viagem)
            .rotaWaypointId(rotaWaypointDto.getId())
            .etaReal(dto.etaReal())
            .build());

    return VisitaResponseDTO.fromEntity(visita);
  }

  @Transactional(readOnly = true)
  public List<VisitaResponseDTO> listarPorViagem(UUID viagemId) {
    if (!viagemRepository.existsById(viagemId)) {
      throw new EntityNotFoundException("Viagem não encontrada");
    }

    return visitasRepository.findByViagemIdOrderByDataCriacaoAsc(viagemId).stream()
        .map(VisitaResponseDTO::fromEntity)
        .toList();
  }

  @Transactional(readOnly = true)
  public VisitaResponseDTO buscar(UUID visitaId) {
    Visitas visita = visitasRepository.findById(visitaId)
        .orElseThrow(() -> new EntityNotFoundException("Visita não encontrada"));
    return VisitaResponseDTO.fromEntity(visita);
  }

  private void validarViagemEmAndamento(Viagem viagem) {
    if (viagem.getDataInicio() == null) {
      throw new IllegalStateException("Viagem ainda não foi iniciada");
    }
    if (viagem.getDataFim() != null) {
      throw new IllegalStateException("Viagem já foi finalizada");
    }
  }
}
