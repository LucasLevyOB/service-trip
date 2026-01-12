package com.sr.servicetrip.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sr.servicetrip.model.Cliente;

import java.util.UUID;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> {

}
