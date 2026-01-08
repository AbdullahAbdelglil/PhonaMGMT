package com.example.PhonaBankTool.UserAccess.RoleManagement.controller;

import com.example.PhonaBankTool.Common.ApiResponse;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.ActionDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.action.ActionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/actions")
public class ActionController {
    private final ActionService actionService;

    public ActionController(ActionService actionService) {
        this.actionService = actionService;
    }

    @GetMapping("")
    public ResponseEntity<ApiResponse> getAllActions() {
        try {
            List<ActionDTO> systemActions = actionService.findAll();
            return ResponseEntity.ok(new ApiResponse(
                    systemActions, "System actions fetched successfully", 200
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @PostMapping("")
    public ResponseEntity<ApiResponse> addListOfActions(@RequestBody List<ActionDTO> actions) {
        try {
            List<ActionDTO> systemActions = actionService.bulkAdd(actions);
            return ResponseEntity.ok(new ApiResponse(
                    systemActions, "System actions added successfully", 200
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }
}
