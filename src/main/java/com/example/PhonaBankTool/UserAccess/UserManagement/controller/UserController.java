package com.example.PhonaBankTool.UserAccess.UserManagement.controller;

import com.example.PhonaBankTool.Common.ApiResponse;
import com.example.PhonaBankTool.LoginAndAuthentication.dto.LdapUserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDisplayDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserSearchCriteria;
import com.example.PhonaBankTool.UserAccess.UserManagement.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("")
    public ResponseEntity<ApiResponse> getAllUsers(@RequestParam(name = "page", defaultValue = "0") int page,
                                                   @RequestParam(name = "size", defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<UserDTO> users = userService.findAll(pageable);
            Page<UserDisplayDTO> userDisplayDTOPage = users.map(userService::mapToUserDisplayDTO);
            return ResponseEntity.ok(
                    new ApiResponse(userDisplayDTOPage, "Users fetched successfully", 200)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse> getUserById(@PathVariable("userId") String userId) {
        try {
            Optional<UserDTO> user = userService.findByUserId(userId);
            UserDTO userDTO = new UserDTO();
            if (user.isEmpty()) {
                LdapUserDTO ldapUserDTO = userService.searchAD(userId);
                userDTO.setUserId(ldapUserDTO.getsAMAccountName());
                userDTO.setName(ldapUserDTO.getDisplayName());
                userDTO.setDeptCode(ldapUserDTO.getDepartment());
                userDTO.setActive(false);
                userDTO.setDeleted(null);
            } else {
                userDTO = user.get();
            }
            UserDisplayDTO displayDTO = userService.mapToUserDisplayDTO(userDTO);
            return ResponseEntity.ok(
                    new ApiResponse(displayDTO, "Users fetched successfully", 200)
            );
        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new ApiResponse(null, e.getMessage(), 404));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse> search(@RequestParam(value = "userId", required = false) String userId,
                                              @RequestParam(value = "name", required = false) String name,
                                              @RequestParam(value = "deptCode", required = false) String deptCode,
                                              @RequestParam(value = "roleId", required = false) Long roleId,
                                              @RequestParam(value = "active", required = false) Boolean active,
                                              @RequestParam(name = "page", defaultValue = "0") int page,
                                              @RequestParam(name = "size", defaultValue = "10") int size) {

        try {
            Pageable pageable = PageRequest.of(page, size);
            UserSearchCriteria criteria = new UserSearchCriteria(userId, name, roleId, deptCode, active);
            Page<UserDisplayDTO> users = userService.search(criteria, pageable).map(userService::mapToUserDisplayDTO);
            return ResponseEntity.ok(
                    new ApiResponse(users, "Users fetched successfully", 200)
            );
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new ApiResponse(null, e.getMessage(), 500)
            );
        }
    }

}
