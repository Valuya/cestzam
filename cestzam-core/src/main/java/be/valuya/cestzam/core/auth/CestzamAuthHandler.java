package be.valuya.cestzam.core.auth;

import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.session.CestzamSession;

public interface CestzamAuthHandler {
    String getMethod();

    CestzamSession processAuthSession(CestzamSession cestzamSession, boolean block) throws CestzamClientError;

}
