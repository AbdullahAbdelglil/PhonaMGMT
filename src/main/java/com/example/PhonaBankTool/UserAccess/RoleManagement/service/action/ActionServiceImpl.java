package com.example.PhonaBankTool.UserAccess.RoleManagement.service.action;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.ActionDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.mapper.ActionMapper;
import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Action;
import com.example.PhonaBankTool.UserAccess.RoleManagement.repository.ActionRepo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ActionServiceImpl implements ActionService {

    private final Logger log = LoggerFactory.getLogger(ActionServiceImpl.class);
    private final ActionRepo actionRepo;
    private final ActionMapper actionMapper;

    public ActionServiceImpl(ActionRepo actionRepo, ActionMapper actionMapper) {
        this.actionRepo = actionRepo;
        this.actionMapper = actionMapper;
    }

    @Override
    public List<ActionDTO> findAll() {
        log.debug("get all actions");
        return actionRepo.findAll().stream().map(actionMapper::toDto).toList();
    }

    @Override
    public Optional<ActionDTO> findById(Long id) {
        log.debug("get use case by id {}", id);
        return Optional.empty();
    }

    @Override
    public ActionDTO save(ActionDTO useCase) {
        log.debug("save use case {}", useCase);
        Action entity = actionMapper.toEntity(useCase);
        entity = actionRepo.save(entity);
        return actionMapper.toDto(entity);
    }

    @Override
    public void delete(Long id) {
        log.debug("delete use case by id {}", id);
        actionRepo.deleteById(id);
    }

    @Override
    public List<ActionDTO> bulkAdd(List<ActionDTO> actions) {
        log.debug("add list of actions {}", actions);
        List<Action> actionsList = actions.stream().map(actionMapper::toEntity).toList();
        for(var a : actionsList) {
            a.setCode(generateActionsCodeFromName(a.getName()));
        }
        actionsList = actionRepo.saveAll(actionsList);
        return actionsList.stream().map(actionMapper::toDto).toList();
    }

    private String generateActionsCodeFromName(String name) {
        return name.replaceAll("\\s+", "_").toUpperCase();
    }

}
