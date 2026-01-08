package com.example.PhonaBankTool.UserAccess.RoleManagement.service.title;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleTitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.AssignRoleToTitleRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TitleService {
    TitleDTO save(TitleDTO dto);
    List<TitleDTO> findAll();
    Page<TitleDTO> findAllSorted(Pageable page);
    TitleDTO findByCode(String code);
    TitleDTO findById(Long titleId);
    boolean existsByCode(String titleName);
    TitleDTO changeTitleRole(Long titleId, AssignRoleToTitleRequest request);
    void delete(Long titleId);
    List<RoleTitleDTO> findByRoleId(Long roleId);
}
