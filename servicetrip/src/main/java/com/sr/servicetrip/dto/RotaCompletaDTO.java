package com.sr.servicetrip.dto;

import java.util.List;
import java.util.UUID;

import com.sr.servicetrip.model.enums.RotaStatus;

public record RotaCompletaDTO(
        UUID id,
        String nome,
        RotaStatus status,
        Integer tempoEstimadoTotal,
        List<RotaWaypointDetalheDTO> waypoints) {
}
