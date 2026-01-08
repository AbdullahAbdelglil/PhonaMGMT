package com.example.PhonaBankTool.Common;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@RestController
@RequestMapping("/api/criteria")
public class SearchCriteriaFetcherController {


    @GetMapping("/request/entities")
    public ResponseEntity<ApiResponse> listAllEntities() {
        return ResponseEntity.ok(new ApiResponse(Arrays.stream(EntityType.values()).toList(), "Entities fetched successfully", 200));
    }

    @GetMapping("/request/actions")
    public ResponseEntity<ApiResponse> listAllActions() {
        return ResponseEntity.ok(new ApiResponse(Arrays.stream(ActionType.values()).toList(), "Actions fetched successfully", 200));
    }

    @GetMapping("/request/status")
    public ResponseEntity<ApiResponse> listAllStatus() {
        return ResponseEntity.ok(new ApiResponse(Arrays.stream(RequestStatus.values()).toList(), "Status fetched successfully", 200));
    }

}
