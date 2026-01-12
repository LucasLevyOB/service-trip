package com.sr.servicetrip.service;

import org.springframework.stereotype.Service;

import com.sr.servicetrip.dto.WaypointCreateDTO;
import com.sr.servicetrip.model.Waypoint;
import com.sr.servicetrip.repository.WaypointRepository;

@Service
public class WaypointService {
  private final WaypointRepository waypointRepository;

  WaypointService(WaypointRepository waypointRepository) {
    this.waypointRepository = waypointRepository;
  }

  public Waypoint criar(WaypointCreateDTO dto) {
    Waypoint waypoint = Waypoint.builder()
        .latitude(dto.latitude())
        .longitude(dto.longitude())
        .endereco(dto.endereco())
        .build();

    return waypointRepository.save(waypoint);
  }
}
