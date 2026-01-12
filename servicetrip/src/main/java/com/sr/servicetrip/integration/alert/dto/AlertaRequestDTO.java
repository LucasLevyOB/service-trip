package com.sr.servicetrip.integration.alert.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

import com.sr.servicetrip.model.enums.AlertaTipo;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertaRequestDTO {
  private UUID visitaId;
  private Long atrasoSegundos;
  private AlertaTipo tipo;
}
