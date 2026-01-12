package com.sr.servicetrip.dto;

import java.time.Instant;
import java.util.UUID;

import com.sr.servicetrip.model.enums.RotaWaypointTipo;

public record RotaWaypointDetalheDTO(
        UUID id,
        RotaWaypointTipo tipo,
        Integer seq,
        Instant etaPrevisto,
        WaypointDetalheDTO waypoint) {
}
