package com.example.PhonaBankTool.UserAccess.RoleManagement.service.title;

import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.RoleTitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.request.AssignRoleToTitleRequest;
import com.example.PhonaBankTool.UserAccess.RoleManagement.mapper.TitleMapper;
import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Role;
import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Title;
import com.example.PhonaBankTool.UserAccess.RoleManagement.repository.RoleRepo;
import com.example.PhonaBankTool.UserAccess.RoleManagement.repository.TitleRepo;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TitleServiceImpl implements TitleService {

    private final TitleRepo titleRepo;
    private final RoleRepo roleRepo;
    private final TitleMapper titleMapper;

    private Logger log = LoggerFactory.getLogger(TitleServiceImpl.class);

    public TitleServiceImpl(TitleRepo titleRepo,
                            RoleRepo roleRepo,
                            TitleMapper titleMapper) {
        this.titleRepo = titleRepo;
        this.roleRepo = roleRepo;
        this.titleMapper = titleMapper;
    }

    @Override
    public TitleDTO save(TitleDTO dto) {
        log.info("save title {}", dto);
        Title entity = titleMapper.toEntity(dto);
        String titleCode = generateTitleCode(dto.getTitleName());
        if (existsByCode(titleCode)) {
            throw new IllegalArgumentException("This Title: {"+titleCode+"} is already exists");
        }
        entity.setCode(titleCode);
        entity = titleRepo.save(entity);
        return titleMapper.toDto(entity);
    }

    private String generateTitleCode(String titleName) {
        return titleName.replaceAll("[^a-zA-Z]", "");
    }

    @Override
    public List<TitleDTO> findAll() {
        return titleRepo.findAll().stream().map(titleMapper::toDto).toList();
    }

    @Override
    public Page<TitleDTO> findAllSorted(Pageable page) {
        return titleRepo.findAllByOrderByCreatedAtDesc(page).map(titleMapper::toDto);
    }

    @Override
    public TitleDTO findByCode(String code) {
        log.info("get title by titleName {}", code);
        return titleRepo.findByCode(code).map(titleMapper::toDto).orElseThrow();
    }

    @Override
    public TitleDTO findById(Long titleId) {
        return titleRepo.findById(titleId).map(titleMapper::toDto).orElseThrow();
    }

    @Override
    public boolean existsByCode(String code) {
        return titleRepo.existsByCode(code);
    }

    @Override
    @Transactional
    public TitleDTO changeTitleRole(Long titleId, AssignRoleToTitleRequest request) {


        Title title = titleRepo.findById(titleId).orElseThrow(
                () -> new RuntimeException("Title not found with id: " + titleId)
        );

        Long roleId = request.getRole().getId();
        Role role = roleRepo.findById(roleId).orElseThrow(
                () -> new RuntimeException("Title not found with id: " + roleId)
        );

        title.setRole(role);
        title = titleRepo.save(title);
        return titleMapper.toDto(title);
    }

    @Override
    public void delete(Long titleId) {
        log.debug("delete title by id {}", titleId);
        try {
            titleRepo.deleteById(titleId);
        } catch (RuntimeException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public List<RoleTitleDTO> findByRoleId(Long roleId) {
        List<TitleDTO> titleDTOList = titleRepo.findByRole_Id(roleId).stream().map(titleMapper::toDto).toList();
        return titleDTOList.stream().map(RoleTitleDTO::new).toList();
    }

}
