package com.sr.servicetrip.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sr.servicetrip.model.Waypoint;

import java.util.UUID;

public interface WaypointRepository extends JpaRepository<Waypoint, UUID> {

}
