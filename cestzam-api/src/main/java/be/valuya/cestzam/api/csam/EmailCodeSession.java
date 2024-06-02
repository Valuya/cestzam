package be.valuya.cestzam.api.csam;


import java.time.Instant;

public class EmailCodeSession {

    private String sessionId;

    private Instant expireTime;
    private String email;
    private String language;
    private String errorMessage;

    private Boolean expired;
    private Boolean errored;
    private Boolean authenticated;

}
