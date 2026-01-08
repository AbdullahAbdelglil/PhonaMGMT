package com.example.PhonaBankTool.UserAccess.SuperAdmin;

import com.example.PhonaBankTool.Audit.model.ActionStatus;
import com.example.PhonaBankTool.Audit.model.AdminAction;
import com.example.PhonaBankTool.Audit.model.EntityName;
import com.example.PhonaBankTool.Audit.service.AdminAuditLogService;
import com.example.PhonaBankTool.Common.ApiResponse;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.service.UserService;
import com.example.PhonaBankTool.Util.SecurityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/super-admin")
public class SuperAdminController {

    private final UserService userService;
    private final Logger log = LoggerFactory.getLogger(SuperAdminController.class);
    private final AdminAuditLogService auditService;
    private final SecurityUtil securityUtil;

    public SuperAdminController(UserService userService,
                                AdminAuditLogService auditService,
                                SecurityUtil securityUtil) {
        this.userService = userService;
        this.auditService = auditService;
        this.securityUtil = securityUtil;
    }


    @PutMapping("/users/{userId}/promote")
    public ResponseEntity<ApiResponse> promoteUser(@PathVariable("userId") String userId) {
        log.info("REST request to promote user with id {} to super admin", userId);
        String actionStatus = "";
        try {
            userService.promoteToSuperAdmin(userId);
            actionStatus = ActionStatus.SUCCESS.name();
            return ResponseEntity.ok().body(new ApiResponse(null, "User promoted successfully", 200));
        } catch (UsernameNotFoundException e) {
            log.error("User not found, id {}", userId);
            actionStatus = ActionStatus.FAILED.name();
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), "User not found, id = " + userId, 404));
        } catch (Exception e) {
            actionStatus = ActionStatus.FAILED.name();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), "Error promoting user", 500));
        } finally {
            UserDTO currentUser = securityUtil.getCurrentUserDetails();
            auditService.logAction(currentUser.getUserId(),
                    AdminAction.PROMOTE_USER.name(),
                    EntityName.MW_USER.name(),
                    userId,
                    actionStatus
            );
        }
    }

}


