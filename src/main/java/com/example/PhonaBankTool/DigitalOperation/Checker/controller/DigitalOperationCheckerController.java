package com.example.PhonaBankTool.DigitalOperation.Checker.controller;

import com.example.PhonaBankTool.Common.ApiResponse;
import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.DigitalOperation.Checker.mapper.MakerRequestDTOMapper;
import com.example.PhonaBankTool.DigitalOperation.Checker.service.DigitalOperationCheckerService;
import com.example.PhonaBankTool.DigitalOperation.Maker.dto.DigitalOperationMakerRequestSearchCriteria;
import com.example.PhonaBankTool.DigitalOperation.Maker.model.DigitalOperationMakerRequest;
import com.example.PhonaBankTool.DigitalOperation.Maker.service.DigitalOperationMakerService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/digital-checker")
public class DigitalOperationCheckerController {
    private final DigitalOperationCheckerService digitalOperationCheckerService;
    private final DigitalOperationMakerService digitalOperationMakerService;
    private final MakerRequestDTOMapper mapper;

    public DigitalOperationCheckerController(DigitalOperationCheckerService digitalOperationCheckerService, DigitalOperationMakerService digitalOperationMakerService, MakerRequestDTOMapper mapper) {
        this.digitalOperationCheckerService = digitalOperationCheckerService;
        this.digitalOperationMakerService = digitalOperationMakerService;
        this.mapper = mapper;
    }

    @GetMapping("/requests")
    public ResponseEntity<ApiResponse> getAllRequests(@RequestParam(name= "page", defaultValue = "0") int page,
                                                      @RequestParam(name= "size", defaultValue = "10") int size ) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<MakerRequestDTO> requestsPage = digitalOperationCheckerService.getAllRequests(pageable);
            return ResponseEntity.ok(new ApiResponse(requestsPage, "Requests fetched successfully", 200));
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @GetMapping("/requests/search")
    public ResponseEntity<ApiResponse> search(@RequestParam(name="query", required = false) String query,
                                              @RequestParam(name= "page", defaultValue = "0") int page,
                                              @RequestParam(name= "size", defaultValue = "10") int size) {

        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<MakerRequestDTO> requests = digitalOperationMakerService.search(query, pageable);
            return ResponseEntity.ok(
                    new ApiResponse(requests, "Requests Fetched Successfully", 200)
            );
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @GetMapping("/requests/{requestId}")
    public ResponseEntity<ApiResponse> getRequestInfo(@PathVariable("requestId") Long requestId) {
        try {
            MakerRequestDTO request = digitalOperationCheckerService.getRequestById(requestId);
            return ResponseEntity.ok(new ApiResponse(request, "Request fetched successfully", 200));
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        }  catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @PostMapping("/requests/{requestId}/approve")
    public ResponseEntity<ApiResponse> approveRequest(@PathVariable("requestId") Long requestId) {
        try {
            MakerRequestDTO request = digitalOperationCheckerService.approveRequest(requestId);
            return ResponseEntity.ok(new ApiResponse(request, "Request approved successfully", 200));
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(false, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @PostMapping("/requests/{requestId}/reject")
    public ResponseEntity<ApiResponse> rejectRequest(@PathVariable("requestId") Long requestId,
                                                     @RequestParam(value = "comment", required = false) String comment) {
        try {
            MakerRequestDTO request = digitalOperationCheckerService.rejectRequest(requestId, comment);
            return ResponseEntity.ok(new ApiResponse(request, "Request rejected", 200));
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(false, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }
}
