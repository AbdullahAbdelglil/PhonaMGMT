package com.example.PhonaBankTool.UserAccess.UserManagement.service;


import com.example.PhonaBankTool.LoginAndAuthentication.dto.LdapUserDTO;
import com.example.PhonaBankTool.LoginAndAuthentication.service.ldap.LdapUserService;
import com.example.PhonaBankTool.UserAccess.RoleManagement.dto.TitleDTO;
import com.example.PhonaBankTool.UserAccess.RoleManagement.service.title.TitleService;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserDisplayDTO;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserSearchCriteria;
import com.example.PhonaBankTool.UserAccess.UserManagement.dto.request.BaseUserRequest;
import com.example.PhonaBankTool.UserAccess.UserManagement.mapper.UserMapper;
import com.example.PhonaBankTool.UserAccess.UserManagement.model.User;
import com.example.PhonaBankTool.UserAccess.UserManagement.repository.UserRepo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    private final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private final UserRepo userRepo;
    private final UserMapper userMapper;
    private final TitleService titleService;
    private final LdapUserService ldapUserService;

    public UserServiceImpl(UserRepo userRepo, UserMapper userMapper, TitleService titleService, LdapUserService ldapUserService) {
        this.userRepo = userRepo;
        this.userMapper = userMapper;
        this.titleService = titleService;
        this.ldapUserService = ldapUserService;
    }

    @Override
    public Page<UserDTO> findAll(Pageable page) {
        log.info("Fetch all users, page {}", page.getPageNumber());
        Page<User> users = userRepo.findAll(page);
        return users.map(userMapper::toDto);
    }

    @Override
    public UserDTO findById(Long id) {
        log.info("find user by id {}", id);
        return userRepo.findById(id).map(userMapper::toDto).orElseThrow();
    }

    public Page<UserDTO> search(UserSearchCriteria criteria, Pageable pageable) {
        return userRepo.findAll(UserSpecification.filter(criteria), pageable).map(userMapper::toDto);
    }

    @Override
    public LdapUserDTO searchAD(String userId) {
        try {
            return ldapUserService.findUserByUsername(userId);
        } catch (Exception e) {
            throw e;
        }
    }

    @Override
    public Optional<UserDTO> findByUserId(String userId) {
        log.info("find user by userId {}", userId);
        return userRepo.findByUserId(userId).map(userMapper::toDto);
    }

    @Override
    public boolean existsByUserId(String userId) {
        return userRepo.existsByUserId(userId);
    }

    @Override
    public UserDTO save(UserDTO user) {
        log.info("save user {}", user);
        User entity = userMapper.toEntity(user);
        entity = userRepo.save(entity);
        return userMapper.toDto(entity);
    }

    @Override
    public void deactivate(String userId) {
        log.info("deactivate user with id {}", userId);
        UserDTO user = findByUserId(userId).orElseThrow();
        user.setActive(Boolean.FALSE);
        save(user);
    }

    @Override
    public void activate(String userId) {
        log.info("activate user with id {}", userId);
        UserDTO user = findByUserId(userId).orElseThrow();
        user.setActive(Boolean.TRUE);
        save(user);
    }

    @Override
    public void delete(String userId) {
        log.info("delete user with id {}", userId);
        UserDTO user = findByUserId(userId).orElseThrow();
        user.setDeleted(Boolean.TRUE);
        save(user);
    }

    @Override
    public UserDTO update(String userId, BaseUserRequest request) {
        log.info("update user with id {} by {}", userId, request);
        UserDTO user = findByUserId(userId).orElseThrow();

        String branchCode = request.getDeptCode();
        if (branchCode!=null) {
            user.setDeptCode(branchCode);
        }

        String name = request.getName();
        if(name!=null) {
            user.setName(name);
        }

        TitleDTO title = request.getTitle();
        if(title!=null && title.getId()!=null) {
            user.setTitle(title);
        }

        user.setUpdatedAt(LocalDateTime.now());
        return save(user);
    }

    @Override
    public void promoteToSuperAdmin(String userId) {
        log.info("promote user {} to super admin", userId);
        UserDTO user = findByUserId(userId).orElseThrow(() -> new UsernameNotFoundException("user not found"));
        user.setSuperAdmin(Boolean.TRUE);
    }

    @Override
    public UserDTO assignTitleToUser(String userId, TitleDTO title) {
        log.info("change user {} title to {}", userId, title);
        UserDTO user = findByUserId(userId).orElseThrow(() -> new UsernameNotFoundException("user not found"));
        user.setTitle(title);
        return save(user);
    }

    public UserDisplayDTO mapToUserDisplayDTO(UserDTO userDTO) {
        TitleDTO userTitle = null;
        if(userDTO.isActive()) {
            userTitle = titleService.findById(userDTO.getTitle().getId());
        }
        return new UserDisplayDTO(userDTO.getUserId(),
                userDTO.getName(),
                userDTO.getDeptCode(),
                userTitle,
                userDTO.isActive(),
                userDTO.isDeleted());
    }
}
