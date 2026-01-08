package com.example.PhonaBankTool.UserAccess.Maker.controller;

import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.UserAccess.Maker.service.UserAccessMakerService;
import com.example.PhonaBankTool.Common.ApiResponse;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.*;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.AddUserRequest;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.AssignTitleToUserRequest;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.BaseUserRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maker-admin")
public class UserAccessMakerController {

    private final UserAccessMakerService userAccessMakerService;

    public UserAccessMakerController(UserAccessMakerService userAccessMakerService) {
        this.userAccessMakerService = userAccessMakerService;
    }

    @GetMapping("/my-requests")
    public ResponseEntity<ApiResponse> getCurrentMakerRequests(@RequestParam(name = "page", defaultValue = "0") int page,
                                                               @RequestParam(name = "size", defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<MakerRequestDTO> requests = userAccessMakerService.getCurrentMakerAdminRequests(pageable);
            return ResponseEntity.ok(
                    new ApiResponse(requests, "Requests Fetched Successfully", 200)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse> addNewUser(@Valid @RequestBody AddUserRequest request) {
        try {
            MakerRequestDTO addUserRequest = userAccessMakerService.addUser(request);
            return ResponseEntity.created(null).body(
                    new ApiResponse(addUserRequest, "Add-User Request Created Successfully", 201)
            );
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(null, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @PutMapping("/users/{userId}")
    public ResponseEntity<ApiResponse> editUser(@PathVariable String userId,
                                                @Valid @RequestBody BaseUserRequest request) {

        try {
            MakerRequestDTO editUserRequest = userAccessMakerService.editUser(userId, request);
            return ResponseEntity.created(null).body(
                    new ApiResponse(editUserRequest, "Edit-User Request Created Successfully", 201));
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(null, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @PutMapping("/users/{userId}/title")
    public ResponseEntity<ApiResponse> changeUserTitle(@PathVariable String userId,
                                                       @Valid @RequestBody AssignTitleToUserRequest request) {

        try {
            MakerRequestDTO editUserRequest = userAccessMakerService.assignTitleToUser(userId, request);
            return ResponseEntity.created(null).body(
                    new ApiResponse(editUserRequest, "Edit-User Request Created Successfully", 201));
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(null, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable String userId) {
        try {
            MakerRequestDTO deleteUserRequest = userAccessMakerService.deleteUser(userId);
            return ResponseEntity.created(null).body(
                    new ApiResponse(deleteUserRequest, "Delete User Request Created Successfully", 201));
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(null, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @PutMapping("/users/{userId}/status")
    public ResponseEntity<ApiResponse> changeUserStatus(@PathVariable String userId,
                                                    @RequestParam("active") Boolean active) {

        try {
            MakerRequestDTO activateUserRequest = null;
            if (active) {
                activateUserRequest = userAccessMakerService.activateUser(userId);
            } else {
                activateUserRequest = userAccessMakerService.deactivateUser(userId);
            }
            return ResponseEntity.created(null).body(
                    new ApiResponse(activateUserRequest, "Change User Activity Status Request Created Successfully", 201));
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(null, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @PostMapping("/titles")
    public ResponseEntity<ApiResponse> addNewTitle(@Valid @RequestBody AddTitleRequest request) {
        try {
            MakerRequestDTO addUserRequest = userAccessMakerService.addTitle(request);
            return ResponseEntity.created(null).body(
                    new ApiResponse(addUserRequest, "Add-Title Request Created Successfully", 201)
            );
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(null, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @PutMapping("/titles/{titleId}/role")
    public ResponseEntity<ApiResponse> changeTitleRole(@PathVariable("titleId") Long titleId,
                                                       @RequestBody AssignRoleToTitleRequest request) {
        try {
            MakerRequestDTO assignRolesToTitleRequest = userAccessMakerService.changeTitleRole(titleId, request);
            return ResponseEntity.created(null).body(
                    new ApiResponse(assignRolesToTitleRequest, "Change Title Role Request Created Successfully", 201)
            );
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(null, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @DeleteMapping("/titles/{titleId}")
    public ResponseEntity<ApiResponse> deleteTitle(@PathVariable("titleId") Long titleId) {
        try {
            MakerRequestDTO deleteTitleRequest = userAccessMakerService.deleteTitle(titleId);
            return ResponseEntity.created(null).body(
                    new ApiResponse(deleteTitleRequest, "Delete Title Request Created Successfully", 201)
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

    @PostMapping("/roles")
    public ResponseEntity<ApiResponse> addNewRole(@RequestBody AddRoleRequest request) {
        try {
            MakerRequestDTO addUserRequest = userAccessMakerService.addRole(request);
            return ResponseEntity.created(null).body(
                    new ApiResponse(addUserRequest, "Add Role Request Created Successfully", 201)
            );
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(null, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @PutMapping("/roles/{roleId}")
    public ResponseEntity<ApiResponse> updateRole(@PathVariable("roleId") Long roleId,
                                                         @RequestBody UpdateRoleRequest request) {
        try {
            MakerRequestDTO updateUserRequest = userAccessMakerService.updateRole(roleId, request);
            return ResponseEntity.created(null).body(
                    new ApiResponse(updateUserRequest, "Update Role Request Created Successfully", 201)
            );
        } catch (AuthorizationDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(null, e.getMessage(), 401));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse(null, e.getMessage(), 400)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @DeleteMapping("/roles/{roleId}")
    public ResponseEntity<ApiResponse> deleteRole(@PathVariable("roleId") Long roleId) {
        try {
            MakerRequestDTO deleteRoleRequest = userAccessMakerService.deleteRole(roleId);
            return ResponseEntity.created(null).body(
                    new ApiResponse(deleteRoleRequest, "Delete Role Request Created Successfully", 201)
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

}
