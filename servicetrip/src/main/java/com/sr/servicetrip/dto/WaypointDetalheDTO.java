package com.sr.servicetrip.dto;

import java.util.UUID;

public record WaypointDetalheDTO(
        UUID id,
        Double latitude,
        Double longitude,
        String endereco) {
}
