package be.valuya.cestzam.core.auth.itsme;

public enum ItsmeAuthSessionStatus {
    NEW_SESSSION,
    POKA_YOKA_CHALLENGE_REQUEST,
    AUTHENTICATED,
    EXPIRED,
    ERRORED,
}
