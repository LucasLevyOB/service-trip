package com.sr.servicetrip.integration.gateway;

import java.time.Duration;

import com.sr.servicetrip.model.Visitas;

public interface AlertGateway {
  void registrarAtraso(Visitas visita, Duration atraso);
}
