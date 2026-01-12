package com.sr.servicetrip.integration.gateway;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import com.sr.servicetrip.model.Visitas;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class AlertGatewayImpl implements AlertGateway {

  private final com.sr.servicetrip.integration.alert.AlertClient alertClient;

  @Override
  public void registrarAtraso(Visitas visita, Duration atraso) {
    alertClient.enviarAlerta(com.sr.servicetrip.integration.alert.dto.AlertaRequestDTO.builder()
        .visitaId(visita.getId())
        .atrasoSegundos(atraso.getSeconds())
        .tipo(com.sr.servicetrip.model.enums.AlertaTipo.ATRASO)
        .build());
  }
}
