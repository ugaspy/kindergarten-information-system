package ru.fa.kindergarten.account;

/** Application roles used for server-side authorization. */
public enum Role {
    /** Manages system data, accounts, and parent links. */
    ADMIN,
    /** Maintains groups, child records, and attendance. */
    STAFF,
    /** Views the child linked to the account. */
    PARENT
}
