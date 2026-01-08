package com.example.PhonaBankTool.DigitalOperation.Maker.repository;

import com.example.PhonaBankTool.DigitalOperation.Maker.model.DigitalOperationMakerRequest;
import com.example.PhonaBankTool.UserAccess.Maker.model.MakerAdminRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DigitalOperationMakerRequestRepo extends JpaRepository<DigitalOperationMakerRequest, Long>, JpaSpecificationExecutor<DigitalOperationMakerRequest> {
    Page<DigitalOperationMakerRequest> findAllByOrderByCreatedAtDesc(Pageable page);
    Page<DigitalOperationMakerRequest> findByMakerId(String makerId, Pageable pageable);

    @Query(value = """
            SELECT m FROM DigitalOperationMakerRequest m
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
    Page<DigitalOperationMakerRequest> globalSearch(@Param("query") String query, Pageable pageable);
}
