package be.valuya.cestzam.core.auth.emailcode;

public enum EmailCodeSessionStatus {

    NEW_SESSSION,
    CODE_REQUEST,
    CODE_RESPONSE,
    AUTHENTICATED,
    EXPIRED,
    ERRORED,
}
