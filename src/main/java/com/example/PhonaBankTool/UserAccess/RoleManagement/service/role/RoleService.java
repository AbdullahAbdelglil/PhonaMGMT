package com.example.PhonaBankTool.UserAccess.RoleManagement.service.role;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.DisplayRoleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.AddRoleRequest;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.UpdateRoleRequest;
import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.Set;

public interface RoleService {
    Set<RoleDTO> findAll();
    Page<DisplayRoleDTO> findAllSorted(Pageable pageable);
    Optional<RoleDTO> findById(Long id);
    DisplayRoleDTO getDisplayRoleDTOById(Long id);
    DisplayRoleDTO getDisplayRoleDTOById(Role role);
    RoleDTO save(AddRoleRequest role);
    void delete(Long id);
    boolean existsByCode(String roleCode);
    void updateRole(Long roleId, UpdateRoleRequest assignRequest);
}
