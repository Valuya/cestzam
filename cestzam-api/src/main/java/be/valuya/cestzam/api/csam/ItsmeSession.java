package be.valuya.cestzam.api.csam;

import be.valuya.cestzam.api.model.CestzamSession;

import java.time.Instant;

public class ItsmeSession extends CestzamSession {

    private Instant expireTime;
    private String pokaYokeUrl;
    private String language;
    private String errorMessage;

    private Boolean expired;
    private Boolean errored;
    private Boolean authenticated;

}
