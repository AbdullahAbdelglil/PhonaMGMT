package com.example.PhonaBankTool.UserAccess.Maker.repository;

import com.example.PhonaBankTool.UserAccess.Maker.model.MakerAdminRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Repository;

@Repository
public interface MakerAdminRequestRepo extends JpaRepository<MakerAdminRequest, Long>, JpaSpecificationExecutor<MakerAdminRequest> {
    Page<MakerAdminRequest> findAllByOrderByCreatedAtDesc(Pageable page);
    Page<MakerAdminRequest> findMakerAdminRequestByMakerId(Long makerId, Pageable pageable);

    @Query(value = """
            SELECT m FROM MakerAdminRequest m
            WHERE
            LOWER(m.entityType) LIKE LOWER(CONCAT('%', :query, '%'))
            OR
            LOWER(m.action) LIKE LOWER(CONCAT('%', :query, '%'))
            OR
            LOWER(m.status) LIKE LOWER(CONCAT('%', :query, '%'))
            OR
            LOWER(m.makerId) LIKE LOWER(CONCAT('%', :query, '%'))
            OR
            LOWER(m.checkerId) LIKE LOWER(CONCAT('%', :query, '%'))
            """)
    Page<MakerAdminRequest> globalSearch(@Param("query") String query, Pageable pageable);
}
