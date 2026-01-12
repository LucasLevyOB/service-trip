package com.sr.servicetrip.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sr.servicetrip.model.Visitas;
import com.sr.servicetrip.repository.VisitasRepository;

import java.time.Duration;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VisitasMonitorService {

  private final VisitasRepository visitasRepository;
  private final com.sr.servicetrip.integration.gateway.AlertGateway alertGateway;
  private final com.sr.servicetrip.integration.gateway.RouteGateway routeGateway;

  @Value("${alerts.monitor.atraso-minutos:1}")
  private long atrasoMinimoMinutos;

  @Transactional
  public void processarAtrasosPendentes() {
    List<Visitas> visitas = visitasRepository.buscarVisitasElegiveisParaAlerta();
    if (visitas.isEmpty()) {
      log.debug("Nenhuma visita elegível para alerta de atraso");
      return;
    }

    Duration atrasoMinimo = Duration.ofMinutes(atrasoMinimoMinutos);

    for (Visitas visita : visitas) {
      Duration atraso = calcularAtraso(visita);
      if (atraso.isNegative() || atraso.compareTo(atrasoMinimo) < 0) {
        continue;
      }
      alertGateway.registrarAtraso(visita, atraso);
      visita.setAlertaAtrasoEnviado(true);
      visitasRepository.save(visita);
    }
  }

  private Duration calcularAtraso(Visitas visita) {
    if (visita.getEtaReal() == null) {
      return Duration.ZERO;
    }

    var waypointDto = routeGateway.findRotaWaypointById(visita.getRotaWaypointId())
        .orElse(null);

    if (waypointDto == null || waypointDto.getEtaPrevisto() == null) {
      return Duration.ZERO;
    }

    return Duration.between(waypointDto.getEtaPrevisto(), visita.getEtaReal());
  }
}
