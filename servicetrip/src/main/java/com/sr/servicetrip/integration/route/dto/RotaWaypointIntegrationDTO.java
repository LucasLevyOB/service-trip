package com.sr.servicetrip.integration.route.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

import com.sr.servicetrip.model.enums.RotaWaypointTipo;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RotaWaypointIntegrationDTO {
  private UUID id;
  private RotaWaypointTipo tipo;
  private Integer seq;
  private Instant etaPrevisto;

  // Waypoint fields flattened for convenience or nested if preferred.
  // Flattening is often easier for DTOs.
  private UUID waypointId;
  private Double latitude;
  private Double longitude;
  private String endereco;
}
