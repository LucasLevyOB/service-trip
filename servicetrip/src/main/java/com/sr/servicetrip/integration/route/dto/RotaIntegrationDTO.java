package com.sr.servicetrip.integration.route.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

import com.sr.servicetrip.model.enums.RotaStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RotaIntegrationDTO {
  private UUID id;
  private String nome;
  private RotaStatus status;
  private Integer tempoEstimadoTotal;
}
