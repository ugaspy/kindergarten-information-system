package ru.fa.kindergarten.attendance;

/** Supported daily attendance states. */
public enum AttendanceStatus {
    /** The child attended on the recorded date. */
    PRESENT,
    /** The child was absent without a recorded reason. */
    ABSENT,
    /** The child was absent due to illness. */
    SICK,
    /** The child was away on planned leave. */
    VACATION
}
