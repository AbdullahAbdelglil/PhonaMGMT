package com.example.PhonaBankTool.UserAccess.RoleManagement.repository;

import com.example.PhonaBankTool.UserAccess.RoleManagement.model.Title;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TitleRepo extends JpaRepository<Title, Long> {
    Optional<Title> findByCode(String code);
    boolean existsByCode(String code);
    Page<Title> findAllByOrderByCreatedAtDesc(Pageable page);
    List<Title> findByRole_Id(Long roleId);
}
