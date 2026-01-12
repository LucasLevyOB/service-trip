package com.sr.servicetrip.integration.gateway;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import com.sr.servicetrip.integration.route.dto.RotaIntegrationDTO;
import com.sr.servicetrip.integration.route.dto.RotaWaypointIntegrationDTO;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RouteGatewayImpl implements RouteGateway {

  private final com.sr.servicetrip.integration.route.RouteClient routeClient;

  @Override
  public Optional<RotaIntegrationDTO> findRotaById(UUID id) {
    try {
      return Optional.ofNullable(routeClient.getRota(id));
    } catch (feign.FeignException.NotFound e) {
      return Optional.empty();
    }
  }

  @Override
  public Optional<RotaWaypointIntegrationDTO> findRotaWaypointById(UUID id) {
    try {
      return Optional.ofNullable(routeClient.getWaypointById(id));
    } catch (feign.FeignException.NotFound e) {
      return Optional.empty();
    }
  }

  @Override
  public List<RotaWaypointIntegrationDTO> findWaypointsByRotaId(UUID rotaId) {
    return routeClient.getWaypoints(rotaId);
  }
}
