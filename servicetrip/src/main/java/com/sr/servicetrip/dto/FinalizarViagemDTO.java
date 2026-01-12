package com.sr.servicetrip.dto;

import java.time.Instant;

public record FinalizarViagemDTO(
        Instant dataFim,
        Integer tempoRealTotal) {
}
