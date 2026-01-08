package com.example.PhonaBankTool.DigitalOperation.Maker.service;

import com.example.PhonaBankTool.DigitalOperation.Maker.dto.DigitalOperationMakerRequestSearchCriteria;
import com.example.PhonaBankTool.DigitalOperation.Maker.model.DigitalOperationMakerRequest;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

public class DigitalOperationMakerSpecification {
    public static Specification<DigitalOperationMakerRequest> filter(DigitalOperationMakerRequestSearchCriteria criteria) {
        return Specification.allOf(entityType(criteria.getEntityType()))
                .and(entityId(criteria.getEntityId()))
                .and(action(criteria.getAction()))
                .and(status(criteria.getStatus()))
                .and(makerId(criteria.getMakerId()))
                .and(checkerId(criteria.getCheckerId()))
                .and(createdAtFrom(criteria.getCreatedAtFrom()))
                .and(createdAtTo(criteria.getCreatedAtTo()));
    }

    private static Specification<DigitalOperationMakerRequest> entityType(String entityType) {
        return (root, query, cb) ->
                (entityType == null || entityType.isBlank()) ? null :
                        cb.equal(root.get("entityType"), entityType);
    }

    private static Specification<DigitalOperationMakerRequest> entityId(String entityId) {
        return (root, query, cb) ->
                Objects.isNull(entityId) ? null :
                        cb.equal(root.get("entityId"), entityId);
    }

    private static Specification<DigitalOperationMakerRequest> action(String action) {
        return (root, query, cb) ->
                (action == null || action.isBlank()) ? null :
                        cb.equal(root.get("action"), action);
    }

    private static Specification<DigitalOperationMakerRequest> status(String status) {
        return (root, query, cb) ->
                (status == null || status.isBlank()) ? null :
                        cb.equal(root.get("status"), status);
    }

    private static Specification<DigitalOperationMakerRequest> makerId(String makerId) {
        return (root, query, cb) ->
                Objects.isNull(makerId) ? null :
                        cb.equal(root.get("makerId"), makerId);
    }

    private static Specification<DigitalOperationMakerRequest> checkerId(String checkerId) {
        return (root, query, cb) ->
                Objects.isNull(checkerId) ? null :
                        cb.equal(root.get("checkerId"), checkerId);
    }

    private static Specification<DigitalOperationMakerRequest> createdAtFrom(java.time.LocalDateTime from) {
        return (root, query, cb) ->
                Objects.isNull(from) ? null :
                        cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    private static Specification<DigitalOperationMakerRequest> createdAtTo(java.time.LocalDateTime to) {
        return (root, query, cb) ->
                Objects.isNull(to) ? null :
                        cb.lessThanOrEqualTo(root.get("createdAt"), to);
    }
}
