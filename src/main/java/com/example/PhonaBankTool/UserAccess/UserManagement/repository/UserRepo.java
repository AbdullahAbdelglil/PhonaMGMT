package com.example.PhonaBankTool.UserAccess.UserManagement.repository;

import com.example.PhonaBankTool.UserAccess.UserManagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    Optional<User> findByUserId(String userId);
    Long countByUserId(String userId);
    boolean existsByUserId(String userId);
}
