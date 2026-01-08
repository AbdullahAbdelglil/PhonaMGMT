package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.controller;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientSearchCriteria;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.service.ClientService;
import com.example.PhonaBankTool.Common.ApiResponse;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.SubscriptionDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.service.SubscriptionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse> search(@RequestParam(value = "clientId", required = false) String clientId,
                                              @RequestParam(value = "subscriptionId", required = false) String subscriptionId,
                                              @RequestParam(name = "page", defaultValue = "0") int page,
                                              @RequestParam(name = "size", defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            ClientSearchCriteria criteria = new ClientSearchCriteria(clientId, subscriptionId);
            Page<ClientDTO> client = clientService.search(criteria, pageable);
            return ResponseEntity.ok(new ApiResponse(client, "Client fetched successfully", 200));
        } catch (NullPointerException e) {
            return ResponseEntity.status(404).body(
                    new ApiResponse(false, e.getMessage(), 404)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, e.getMessage(), 500)
            );
        }
    }

    @GetMapping("")
    public ResponseEntity<ApiResponse> getClientByClientId(@RequestParam(value = "clientId", required = false) String clientId) {
        try {
            Pageable pageable = PageRequest.of(0, 1);
            ClientDTO client = clientService.findByClientId(clientId).orElseThrow(() -> new NullPointerException("Client not found"));
            Page<ClientDTO> result = new PageImpl<>(List.of(client), pageable, 1);
            return ResponseEntity.ok(new ApiResponse(result, "Client data fetched successfully", 200));
        } catch (NullPointerException e) {
            return ResponseEntity.status(404).body(
                    new ApiResponse(false, e.getMessage(), 404)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, e.getMessage(), 500)
            );
        }
    }

    @GetMapping("/{clientId}/beneficiaries")
    public ResponseEntity<ApiResponse> getClientBeneficiaries(@PathVariable("clientId") String clientId)
    {
        try {
            var beneficiaries = clientService.getClientBeneficiariesData(clientId);
            return ResponseEntity.ok(new ApiResponse(beneficiaries, "beneficiaries fetched successfully", 200));
        } catch (NullPointerException e) {
            return ResponseEntity.status(404).body(
                    new ApiResponse(false, e.getMessage(), 404)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, e.getMessage(), 500)
            );
        }
    }
}
