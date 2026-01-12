package com.sr.servicetrip.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "viagem")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Viagem {
  @Id
  @GeneratedValue
  private UUID id;

  @Column(name = "id_rota", nullable = false)
  private UUID rotaId;

  @Column(name = "veiculo_ref")
  private String veiculoRef;

  @Column(name = "tempo_real_total")
  private Integer tempoRealTotal;

  @Column(name = "data_inicio")
  private Instant dataInicio;

  @Column(name = "data_fim")
  private Instant dataFim;
}
