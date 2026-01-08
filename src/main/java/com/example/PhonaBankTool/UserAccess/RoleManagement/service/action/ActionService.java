package com.example.PhonaBankTool.UserAccess.RoleManagement.service.action;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.ActionDTO;

import java.util.List;
import java.util.Optional;

public interface ActionService {
    List<ActionDTO> findAll();
    Optional<ActionDTO> findById(Long id);
    ActionDTO save(ActionDTO useCase);
    void delete(Long id);
    List<ActionDTO> bulkAdd(List<ActionDTO> actions);
}
