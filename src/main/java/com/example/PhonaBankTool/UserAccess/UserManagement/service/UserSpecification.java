package com.example.PhonaBankTool.UserAccess.UserManagement.service;

import com.example.PhonaBankTool.UserAccess.UserManagement.dto.UserSearchCriteria;
import com.example.PhonaBankTool.UserAccess.UserManagement.model.User;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

public class UserSpecification {
    public static Specification<User> filter(UserSearchCriteria c) {
        return Specification.allOf(nameContains(c.getName()))
                .and(userIdEquals(c.getUserId()))
                .and(roleEquals(c.getRoleId()))
                .and(activeEquals(c.getActive()))
                .and(deptCodeEquals(c.getDeptCode()));
    }

    private static Specification<User> nameContains(String name) {
        return (root, query, cb) ->
                (name == null || name.isBlank()) ? null :
                        cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    private static Specification<User> userIdEquals(String userId) {
        return (root, query, cb) ->
                (userId == null || userId.isBlank()) ? null :
                        cb.equal(cb.lower(root.get("userId")), userId.toLowerCase());
    }

    private static Specification<User> roleEquals(Long roleId) {
        return (root, query, cb) ->
                Objects.isNull(roleId) ? null :
                        cb.equal(root.get("title").get("role").get("id"), roleId);
    }

    private static Specification<User> activeEquals(Boolean active) {
        return (root, query, cb) ->
                Objects.isNull(active) ? null :
                        cb.equal(root.get("active"), active);
    }

    private static Specification<User> deptCodeEquals(String deptCode) {
        return (root, query, cb) ->
                (deptCode == null || deptCode.isBlank()) ? null :
                        cb.equal(cb.lower(root.get("deptCode")),  deptCode.toLowerCase());
    }
}
