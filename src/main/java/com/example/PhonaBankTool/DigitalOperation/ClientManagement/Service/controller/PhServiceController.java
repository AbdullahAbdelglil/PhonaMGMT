package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.controller;

import com.example.PhonaBankTool.Common.ApiResponse;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.dto.PhServiceDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.mapper.PhServiceMapper;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.repo.PhServiceRepo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/services")
public class PhServiceController {

    private final PhServiceRepo phServiceRepo;
    private final PhServiceMapper phServiceMapper;

    public PhServiceController(PhServiceRepo phServiceRepo, PhServiceMapper phServiceMapper) {
        this.phServiceRepo = phServiceRepo;
        this.phServiceMapper = phServiceMapper;
    }

    @GetMapping("")
    public ResponseEntity<ApiResponse> getAllServices() {
        try {
            List<PhServiceDTO> services = phServiceRepo.findAll().stream().map(phServiceMapper::toDto).toList();
            return ResponseEntity.ok(new ApiResponse(services, "Services fetched successfully", 200));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, e.getMessage(), 500)
            );
        }
    }

    @GetMapping("/{serviceId}")
    public ResponseEntity<ApiResponse> getServiceById(@PathVariable("serviceId") Long serviceId) {
        try {
            PhServiceDTO service = phServiceRepo.findById(serviceId).map(phServiceMapper::toDto).orElseThrow();
            return ResponseEntity.ok(new ApiResponse(service, "Service fetched successfully", 200));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, e.getMessage(), 500)
            );
        }
    }
}
