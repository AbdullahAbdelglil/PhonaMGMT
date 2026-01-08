package com.example.PhonaBankTool.UserAccess.Maker.service;

import com.example.PhonaBankTool.UserAccess.Maker.dto.MakerAdminRequestSearchCriteria;
import com.example.PhonaBankTool.UserAccess.Maker.model.MakerAdminRequest;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

public class UserAccessMakerSpecification {
    public static Specification<MakerAdminRequest> filter(MakerAdminRequestSearchCriteria criteria) {
        return Specification.allOf(entityType(criteria.getEntityType()))
                .and(entityId(criteria.getEntityId()))
                .and(action(criteria.getAction()))
                .and(status(criteria.getStatus()))
                .and(makerId(criteria.getMakerId()))
                .and(checkerId(criteria.getCheckerId()))
                .and(createdAtFrom(criteria.getCreatedAtFrom()))
                .and(createdAtTo(criteria.getCreatedAtTo()));
    }

    private static Specification<MakerAdminRequest> entityType(String entityType) {
        return (root, query, cb) ->
                (entityType == null || entityType.isBlank()) ? null :
                        cb.equal(root.get("entityType"), entityType);
    }

    private static Specification<MakerAdminRequest> entityId(String entityId) {
        return (root, query, cb) ->
                Objects.isNull(entityId) ? null :
                        cb.equal(root.get("entityId"), entityId);
    }

    private static Specification<MakerAdminRequest> action(String action) {
        return (root, query, cb) ->
                (action == null || action.isBlank()) ? null :
                        cb.equal(root.get("action"), action);
    }

    private static Specification<MakerAdminRequest> status(String status) {
        return (root, query, cb) ->
                (status == null || status.isBlank()) ? null :
                        cb.equal(root.get("status"), status);
    }

    private static Specification<MakerAdminRequest> makerId(String makerId) {
        return (root, query, cb) ->
                Objects.isNull(makerId) ? null :
                        cb.equal(root.get("makerId"), makerId);
    }

    private static Specification<MakerAdminRequest> checkerId(String checkerId) {
        return (root, query, cb) ->
                Objects.isNull(checkerId) ? null :
                        cb.equal(root.get("checkerId"), checkerId);
    }

    private static Specification<MakerAdminRequest> createdAtFrom(java.time.LocalDateTime from) {
        return (root, query, cb) ->
                Objects.isNull(from) ? null :
                        cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    private static Specification<MakerAdminRequest> createdAtTo(java.time.LocalDateTime to) {
        return (root, query, cb) ->
                Objects.isNull(to) ? null :
                        cb.lessThanOrEqualTo(root.get("createdAt"), to);
    }
}
