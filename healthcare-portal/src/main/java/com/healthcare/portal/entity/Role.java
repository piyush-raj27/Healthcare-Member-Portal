package com.healthcare.portal.entity;

/**
 * System roles driving RBAC decisions across the portal.
 * ADMIN   - full access: manage members, manage users, view all data
 * PROVIDER - clinical access: search members, view/update medical history
 */
public enum Role {
    ADMIN,
    PROVIDER
}
