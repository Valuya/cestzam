package be.valuya.cestzam.api.csam;

import java.time.Instant;

public class ItsmeSession {

    private String sessionId;

    private Instant expireTime;
    private String pokaYokeUrl;
    private String language;
    private String errorMessage;

    private Boolean expired;
    private Boolean errored;
    private Boolean authenticated;

}
