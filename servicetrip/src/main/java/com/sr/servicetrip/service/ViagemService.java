package com.sr.servicetrip.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sr.servicetrip.dto.CriarViagemDTO;
import com.sr.servicetrip.dto.FinalizarViagemDTO;
import com.sr.servicetrip.dto.IniciarViagemDTO;
import com.sr.servicetrip.dto.RotaCompletaDTO;
import com.sr.servicetrip.dto.RotaWaypointDetalheDTO;
import com.sr.servicetrip.dto.ViagemResponseDTO;
import com.sr.servicetrip.dto.WaypointDetalheDTO;
import com.sr.servicetrip.model.Viagem;
import com.sr.servicetrip.model.enums.RotaStatus;
import com.sr.servicetrip.repository.ViagemRepository;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ViagemService {

  private final ViagemRepository viagemRepository;

  private final com.sr.servicetrip.integration.gateway.RouteGateway routeGateway;

  public ViagemResponseDTO criar(CriarViagemDTO dto) {
    var rotaDto = routeGateway.findRotaById(dto.rotaId())
        .orElseThrow(() -> new EntityNotFoundException("Rota não encontrada"));

    if (rotaDto.getStatus() != RotaStatus.PLANEJADA) {
      throw new IllegalStateException("A rota precisa estar planejada para gerar viagens");
    }

    Viagem viagem = viagemRepository.save(
        Viagem.builder()
            .rotaId(rotaDto.getId())
            .veiculoRef(dto.veiculoRef())
            .build());

    return ViagemResponseDTO.fromEntity(viagem);
  }

  public ViagemResponseDTO iniciar(UUID viagemId, IniciarViagemDTO dto) {
    Viagem viagem = buscarEntidade(viagemId);

    if (viagem.getDataInicio() != null) {
      throw new IllegalStateException("Viagem já foi iniciada");
    }

    Instant inicio = dto != null && dto.dataInicio() != null
        ? dto.dataInicio()
        : Instant.now();
    viagem.setDataInicio(inicio);

    return ViagemResponseDTO.fromEntity(viagem);
  }

  public ViagemResponseDTO finalizar(UUID viagemId, FinalizarViagemDTO dto) {
    Viagem viagem = buscarEntidade(viagemId);

    if (viagem.getDataInicio() == null) {
      throw new IllegalStateException("Viagem ainda não foi iniciada");
    }
    if (viagem.getDataFim() != null) {
      throw new IllegalStateException("Viagem já foi finalizada");
    }

    Instant fim = dto != null && dto.dataFim() != null
        ? dto.dataFim()
        : Instant.now();

    if (fim.isBefore(viagem.getDataInicio())) {
      throw new IllegalArgumentException("Data de término não pode ser anterior ao início");
    }

    viagem.setDataFim(fim);

    Integer tempoCalculado = dto != null ? dto.tempoRealTotal() : null;
    if (tempoCalculado == null) {
      long minutos = Duration.between(viagem.getDataInicio(), fim).toMinutes();
      tempoCalculado = Math.toIntExact(minutos);
    }
    if (tempoCalculado < 0) {
      throw new IllegalArgumentException("Tempo real total inválido");
    }

    viagem.setTempoRealTotal(tempoCalculado);

    return ViagemResponseDTO.fromEntity(viagem);
  }

  @Transactional(readOnly = true)
  public ViagemResponseDTO buscar(UUID viagemId) {
    return ViagemResponseDTO.fromEntity(buscarEntidade(viagemId));
  }

  @Transactional(readOnly = true)
  public List<ViagemResponseDTO> listarPorRota(UUID rotaId) {
    return viagemRepository.findByRotaId(rotaId).stream()
        .map(ViagemResponseDTO::fromEntity)
        .toList();
  }

  @Transactional(readOnly = true)
  public RotaCompletaDTO rotaCompletaDaViagem(UUID viagemId) {
    Viagem viagem = buscarEntidade(viagemId);

    // Fetch Rota details again if needed, or just use ID.
    // To implement existing logic, we need the Route details.
    var rotaDto = routeGateway.findRotaById(viagem.getRotaId())
        .orElseThrow(() -> new EntityNotFoundException("Rota não encontrada no serviço de rotas"));

    List<RotaWaypointDetalheDTO> waypoints = routeGateway.findWaypointsByRotaId(rotaDto.getId()).stream()
        .map(this::mapWaypoint)
        .toList();

    return new RotaCompletaDTO(
        rotaDto.getId(),
        rotaDto.getNome(),
        rotaDto.getStatus(),
        rotaDto.getTempoEstimadoTotal(),
        waypoints);
  }

  private RotaWaypointDetalheDTO mapWaypoint(com.sr.servicetrip.integration.route.dto.RotaWaypointIntegrationDTO dto) {
    WaypointDetalheDTO waypointDetalhe = new WaypointDetalheDTO(
        dto.getWaypointId(),
        dto.getLatitude(),
        dto.getLongitude(),
        dto.getEndereco());

    return new RotaWaypointDetalheDTO(
        dto.getId(),
        dto.getTipo(),
        dto.getSeq(),
        dto.getEtaPrevisto(),
        waypointDetalhe);
  }

  private Viagem buscarEntidade(UUID viagemId) {
    return viagemRepository.findById(viagemId)
        .orElseThrow(() -> new EntityNotFoundException("Viagem não encontrada"));
  }
}
