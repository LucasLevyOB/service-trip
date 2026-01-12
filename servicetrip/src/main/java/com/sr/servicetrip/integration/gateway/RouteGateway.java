package com.sr.servicetrip.integration.gateway;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.sr.servicetrip.integration.route.dto.RotaIntegrationDTO;
import com.sr.servicetrip.integration.route.dto.RotaWaypointIntegrationDTO;

public interface RouteGateway {
  Optional<RotaIntegrationDTO> findRotaById(UUID id);

  Optional<RotaWaypointIntegrationDTO> findRotaWaypointById(UUID id);

  List<RotaWaypointIntegrationDTO> findWaypointsByRotaId(UUID rotaId);
}
