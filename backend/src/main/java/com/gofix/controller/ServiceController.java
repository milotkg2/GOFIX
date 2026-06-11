package com.gofix.controller;

import com.gofix.dto.ServiceResponse;
import com.gofix.service.ServiceItemService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final ServiceItemService serviceItemService;

    public ServiceController(ServiceItemService serviceItemService) {
        this.serviceItemService = serviceItemService;
    }

    @GetMapping
    public ResponseEntity<List<ServiceResponse>> listActiveServices() {
        return ResponseEntity.ok(serviceItemService.getActiveServices());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceResponse> getActiveService(@PathVariable Long id) {
        return ResponseEntity.ok(serviceItemService.getActiveService(id));
    }
}
