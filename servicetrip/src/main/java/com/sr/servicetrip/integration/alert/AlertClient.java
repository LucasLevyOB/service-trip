package com.sr.servicetrip.integration.alert;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.sr.servicetrip.integration.alert.dto.AlertaRequestDTO;

@FeignClient(name = "alert-service", url = "${app.services.alert.url:http://localhost:8082}")
public interface AlertClient {

  @PostMapping("/alertas")
  void enviarAlerta(@RequestBody AlertaRequestDTO dto);
}
