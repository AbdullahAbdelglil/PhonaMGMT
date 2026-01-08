package com.example.PhonaBankTool.UserAccess.RoleManagement.controller;

import com.example.PhonaBankTool.Common.ApiResponse;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.DisplayRoleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleTitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.role.RoleService;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.title.TitleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;
    private final TitleService titleService;

    private final Logger log = LoggerFactory.getLogger(RoleController.class);

    public RoleController(RoleService roleService, TitleService titleService) {
        this.roleService = roleService;
        this.titleService = titleService;
    }

    @GetMapping("")
    public ResponseEntity<ApiResponse> getAllRoles(@RequestParam(name = "page", defaultValue = "0") int page,
                                                   @RequestParam(name = "size", defaultValue = "10") int size) {
        try {
            log.info("REST request to get all roles");
            Pageable pageable = PageRequest.of(page, size);
            Page<DisplayRoleDTO> roles = roleService.findAllSorted(pageable);
            return ResponseEntity.ok(new ApiResponse(roles, "Roles fetched successfully", 200));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse(null, "Failed to fetch roles", 500));
        }
    }

    @GetMapping("/{roleId}")
    public ResponseEntity<ApiResponse> getRoleById(@PathVariable("roleId") Long roleId) {
        try {
            log.info("REST request to get role {}", roleId);
            DisplayRoleDTO role = roleService.getDisplayRoleDTOById(roleId);
            return ResponseEntity.ok(new ApiResponse(role, "Role data fetched successfully", 200));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(new ApiResponse(null, "Role not found", 404));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse(null, "Failed to fetch roles", 500));
        }
    }


    @GetMapping("/{roleId}/titles")
    public ResponseEntity<ApiResponse> getRoleTitlesById(@PathVariable("roleId") Long roleId) {
        try {
            log.info("REST request to get role-titles {}", roleId);
            List<RoleTitleDTO> roleTitles = titleService.findByRoleId(roleId);
            return ResponseEntity.ok(new ApiResponse(roleTitles, "Role-Titles data fetched successfully", 200));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(new ApiResponse(null, "Role not found", 404));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(new ApiResponse(null, "Failed to fetch roles", 500));
        }
    }
}
