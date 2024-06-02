package be.valuya.cestzam.api.model;

import java.time.Instant;

public class CestzamSession {

    private String id;
    private CestzamSessionStatus status;

    private Instant expireTime;

}
