package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.controller;

import com.example.PhonaBankTool.Common.ApiResponse;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.SubscriptionDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.service.SubscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/subscriptions")
public class SubscriptionController {
    private static final Logger log = LoggerFactory.getLogger(SubscriptionController.class);
    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<ApiResponse> getClientSubscriptions(@PathVariable("clientId") Long clientId) {
        try {
            Set<SubscriptionDTO> subscriptions = subscriptionService.getActiveClientSubscriptions(clientId);
            return ResponseEntity.ok(
                    new ApiResponse(subscriptions, "Client subscriptions fetched successfully", 200)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, "Error fetching client subscriptions", 500)
            );
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse> getUserSubscriptions(@PathVariable("userId") Long userId,
                                                            @RequestParam(value = "page", defaultValue = "0") int page,
                                                            @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date"));
            Page<SubscriptionDTO> subscriptions = subscriptionService.getSubscriptionsMadeByUser(userId, pageable);
            return ResponseEntity.ok(
                    new ApiResponse(subscriptions, "User-made subscriptions fetched successfully", 200)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, "Error fetching user-made subscriptions", 500)
            );
        }
    }

    @GetMapping("/service/{serviceId}")
    public ResponseEntity<ApiResponse> getAllSubscribedCustomers(@PathVariable("serviceId") Long serviceId,
                                                        @RequestParam(value = "page", defaultValue = "0") int page,
                                                        @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date"));
            Page<SubscriptionDTO> subscriptions = subscriptionService.getAllSubscriptionsByServiceId(serviceId, pageable);
            return ResponseEntity.ok(
                    new ApiResponse(subscriptions, "Service subscriptions fetched successfully", 200)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, "Error fetching service subscriptions", 500)
            );
        }
    }

    @PutMapping("")
    public void updateStatus() {
        log.info("started to update all status");
        subscriptionService.updateAllStatus();
        log.info("update all status ended !");
    }
}
