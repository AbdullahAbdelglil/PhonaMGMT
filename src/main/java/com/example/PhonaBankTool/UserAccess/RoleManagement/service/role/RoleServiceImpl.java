package com.example.PhonaBankTool.UserAccess.RoleManagement.service.role;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.DisplayRoleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleTitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.AddRoleRequest;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.UpdateRoleRequest;
import com.example.PhonaBankTool.UserAccess.RoleManagement.mapper.RoleMapper;
import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Action;
import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Role;
import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Title;
import com.example.PhonaBankTool.UserAccess.RoleManagement.repository.ActionRepo;
import com.example.PhonaBankTool.UserAccess.RoleManagement.repository.RoleRepo;

import com.example.PhonaBankTool.UserAccess.RoleManagement.repository.TitleRepo;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.title.TitleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl implements RoleService {

    private final Logger log = LoggerFactory.getLogger(RoleServiceImpl.class);
    private final RoleRepo roleRepo;
    private final ActionRepo actionRepo;
    private final TitleRepo titleRepo;
    private final TitleService titleService;
    private final RoleMapper roleMapper;

    public RoleServiceImpl(RoleRepo roleRepo, ActionRepo actionRepo, TitleRepo titleRepo, TitleService titleService, RoleMapper roleMapper) {
        this.roleRepo = roleRepo;
        this.actionRepo = actionRepo;
        this.titleRepo = titleRepo;
        this.titleService = titleService;
        this.roleMapper = roleMapper;
    }

    @Override
    public Set<RoleDTO> findAll() {
        log.debug("get all roles");
        return roleRepo.findAll().stream().map(roleMapper::toDto).collect(Collectors.toSet());
    }

    @Override
    public Page<DisplayRoleDTO> findAllSorted(Pageable pageable) {
        log.debug("get all roles sorted");
        return roleRepo.findAllByOrderByCreatedAt(pageable).map(this::getDisplayRoleDTOById);
    }


    @Override
    public Optional<RoleDTO> findById(Long id) {
        log.debug("find role by id {}", id);
        return roleRepo.findById(id).map(roleMapper::toDto);
    }

    @Override
    public DisplayRoleDTO getDisplayRoleDTOById(Long id) {
        RoleDTO role = findById(id).orElseThrow();
        List<RoleTitleDTO> titles = titleService.findByRoleId(role.getId());
        return mapToDisplayDTO(role, titles);
    }

    @Override
    public RoleDTO save(AddRoleRequest role) {
        log.debug("save role {}", role);
        Role entity = roleMapper.toEntity(role);
        String roleCode = role.getCode();
        if (existsByCode(roleCode)) {
            throw new IllegalArgumentException("This Role: {" + roleCode + "} is already exists");
        }
        entity.setCode(roleCode);
        entity = roleRepo.save(entity);
        List<Title> titles = role.getTitles();
        if (titles != null && !titles.isEmpty()) {
            updateTitlesRole(titles, entity);
        }
        entity = roleRepo.findById(entity.getId()).orElseThrow();
        return roleMapper.toDto(entity);
    }

    @Override
    public void delete(Long id) {
        log.debug("delete role by id {}", id);
        try {
            roleRepo.deleteById(id);
        } catch (RuntimeException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public boolean existsByCode(String roleCode) {
        return roleRepo.existsByCode(roleCode);
    }

    @Override
    public void updateRole(Long roleId, UpdateRoleRequest request) {
        Role role = roleRepo.findById(roleId).orElseThrow(
                () -> new IllegalArgumentException("Role not found with id: " + roleId)
        );

        if (request.getRoleName() != null && !request.getRoleName().isBlank()) {
            role.setName(request.getRoleName());
        }
        if (request.getCode() != null && !request.getCode().isBlank()) {
            role.setCode(request.getCode());
        }
        if (request.getActions() != null && !request.getActions().isEmpty()) {
            List<Action> actions = actionRepo.findAllById(request.getActions());
            role.setActions(new HashSet<>(actions));
        }
        if (request.getTitles() != null && !request.getTitles().isEmpty()) {
            List<Title> titles = titleRepo.findAllById(request.getTitles());
            if (!titles.isEmpty()) {
                updateTitlesRole(titles, role);
            }
        }
        roleRepo.save(role);
    }

    public DisplayRoleDTO getDisplayRoleDTOById(Role role) {
        List<RoleTitleDTO> titles = titleService.findByRoleId(role.getId());
        RoleDTO dto = roleMapper.toDto(role);
        return mapToDisplayDTO(dto, titles);
    }

    private DisplayRoleDTO mapToDisplayDTO(RoleDTO role, List<RoleTitleDTO> titles) {
        return new DisplayRoleDTO(role.getId(), role.getRoleName(), role.getCode(), role.getActions(),titles);
    }

    private void updateTitlesRole(List<Title> titles, Role role) {
        if (titles != null && !titles.isEmpty()) {
            titles = titleRepo.findAllById(titles.stream().map(Title::getId).toList());
            for (var title : titles) {
                title.setRole(role);
            }
            titleRepo.saveAll(titles);
        }
    }
}
