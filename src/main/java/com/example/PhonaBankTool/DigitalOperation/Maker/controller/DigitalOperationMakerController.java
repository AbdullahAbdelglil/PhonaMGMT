package com.example.PhonaBankTool.DigitalOperation.Maker.controller;

import com.example.PhonaBankTool.Common.ApiResponse;
import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.DigitalOperation.Checker.mapper.MakerRequestDTOMapper;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.SubscriptionDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.AddClientSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.BaseSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.request.UpdateClientSubscriptionRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.request.AddBeneficiaryRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.request.RemoveBeneficiaryRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.model.DigitalOperationMakerRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.service.DigitalOperationMakerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/digital-maker")
public class DigitalOperationMakerController {

    private final DigitalOperationMakerService digitalOperationMakerService;

    public DigitalOperationMakerController(DigitalOperationMakerService digitalOperationMakerService) {
        this.digitalOperationMakerService = digitalOperationMakerService;
    }

    @PostMapping("/clients/{clientId}/beneficiaries")
    public ResponseEntity<ApiResponse> addBeneficiary(@PathVariable("clientId") String clientId,
                                                      @RequestBody AddBeneficiaryRequest request) {

        try {
            request.setClientId(clientId);
            MakerRequestDTO addBeneficiaryRequest = digitalOperationMakerService.addBeneficiary(request);
            return ResponseEntity.created(null).body(
                    new ApiResponse(addBeneficiaryRequest, "Add-Beneficiary Request Created Successfully", 201)
            );
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, e.getMessage(), 401));

        } catch (NullPointerException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(false, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, e.getMessage(), 500)
            );
        }
    }

    @DeleteMapping("/clients/{clientId}/beneficiaries")
    public ResponseEntity<ApiResponse> removeBeneficiary(@PathVariable("clientId") String clientId,
                                                         @RequestParam("clientNumber") String clientNumber) {

        try {
            RemoveBeneficiaryRequest request = new RemoveBeneficiaryRequest(clientId, clientNumber);
            MakerRequestDTO removeBeneficiaryRequest = digitalOperationMakerService.removeBeneficiary(request);
            return ResponseEntity.created(null).body(
                    new ApiResponse(removeBeneficiaryRequest, "Remove-Beneficiary Request Created Successfully", 201)
            );
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, e.getMessage(), 401));
        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(false, e.getMessage(), 404)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, e.getMessage(), 500)
            );
        }
    }

    @PostMapping("/subscriptions")
    public ResponseEntity<ApiResponse> addClientSubscription(@RequestBody AddClientSubscriptionRequest request) {
        try {
            SubscriptionDTO subscriptionDTO = digitalOperationMakerService.addClientSubscription(request);
            return ResponseEntity.created(null).body(
                    new ApiResponse(subscriptionDTO, "Client subscription Added successfully", 201)
            );
        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(404).body(
                    new ApiResponse(false, e.getMessage(), 404)
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(false, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, e.getMessage(), 500)
            );
        }
    }

    @PutMapping("/subscriptions")
    public ResponseEntity<ApiResponse> updateClientSubscription(@RequestBody UpdateClientSubscriptionRequest request) {
        try {
            SubscriptionDTO subscriptionDTO = digitalOperationMakerService.updateClientSubscription(request);
            return ResponseEntity.ok().body(
                    new ApiResponse(subscriptionDTO, "Client subscription updated successfully", 200)
            );
        } catch (UsernameNotFoundException | NullPointerException e) {
            return ResponseEntity.status(404).body(
                    new ApiResponse(false, e.getMessage(), 404)
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(false, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, e.getMessage(), 500)
            );
        }
    }

    @PutMapping("/subscriptions/cancel")
    public ResponseEntity<ApiResponse> cancelClientSubscription(@RequestBody BaseSubscriptionRequest request) {
        try {
            digitalOperationMakerService.cancelSubscription(request);
            return ResponseEntity.ok().body(
                    new ApiResponse(true, "Client subscription canceled successfully", 200)
            );
        } catch (UsernameNotFoundException | NullPointerException e) {
            return ResponseEntity.status(404).body(
                    new ApiResponse(false, e.getMessage(), 404)
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(false, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(false, e.getMessage(), 500)
            );
        }
    }
}
