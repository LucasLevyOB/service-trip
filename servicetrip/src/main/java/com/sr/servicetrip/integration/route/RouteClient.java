package com.sr.servicetrip.integration.route;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.sr.servicetrip.integration.route.dto.RotaIntegrationDTO;
import com.sr.servicetrip.integration.route.dto.RotaWaypointIntegrationDTO;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "route-service", url = "${app.services.route.url:http://localhost:8081}")
public interface RouteClient {

  @GetMapping("/rotas/{id}")
  RotaIntegrationDTO getRota(@PathVariable("id") UUID id);

  @GetMapping("/rotas/{id}/waypoints")
  List<RotaWaypointIntegrationDTO> getWaypoints(@PathVariable("id") UUID id);

  @GetMapping("/rotas/waypoints/{waypointId}")
  RotaWaypointIntegrationDTO getWaypointById(@PathVariable("waypointId") UUID waypointId);
}
