package com.example.PhonaBankTool.UserAccess.Checker.controller;

import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.UserAccess.Checker.service.UserAccessCheckerService;
import com.example.PhonaBankTool.UserAccess.Maker.dto.MakerAdminRequestSearchCriteria;
import com.example.PhonaBankTool.UserAccess.Maker.service.UserAccessMakerService;
import com.example.PhonaBankTool.Common.ApiResponse;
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
@RequestMapping("/api/checker-admin")
public class UserAccessCheckerController {
    private final UserAccessCheckerService userAccessCheckerService;
    private final UserAccessMakerService userAccessMakerService;

    public UserAccessCheckerController(UserAccessCheckerService userAccessCheckerService, UserAccessMakerService userAccessMakerService) {
        this.userAccessCheckerService = userAccessCheckerService;
        this.userAccessMakerService = userAccessMakerService;
    }

    @GetMapping("/requests")
    public ResponseEntity<ApiResponse> getAllRequests(@RequestParam(name= "page", defaultValue = "0") int page,
                                                      @RequestParam(name= "size", defaultValue = "10") int size ) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<MakerRequestDTO> requestsPage = userAccessCheckerService.getAllRequests(pageable);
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
//            MakerAdminRequestSearchCriteria criteria = new MakerAdminRequestSearchCriteria(
//                    entityType, entityId, action, status, makerId, checkerId, createdFrom, createdTo
//            );
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
            Page<MakerRequestDTO> requests = userAccessMakerService.search(query, pageable);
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
            MakerRequestDTO request = userAccessCheckerService.getRequestById(requestId);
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
            MakerRequestDTO request = userAccessCheckerService.approveRequest(requestId);
            return ResponseEntity.ok(new ApiResponse(request, "Request approved successfully", 200));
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

    @PostMapping("/requests/{requestId}/reject")
    public ResponseEntity<ApiResponse> rejectRequest(@PathVariable("requestId") Long requestId,
                                                     @RequestParam(value = "comment", required = false) String comment) {
        try {
            MakerRequestDTO request = userAccessCheckerService.rejectRequest(requestId, comment);
            return ResponseEntity.ok(new ApiResponse(request, "Request rejected", 200));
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
}
