package be.valuya.cestzam.core.auth;

import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.session.CestzamSession;

import java.util.Map;

public interface CestzamAuthHandler {

    Class<? extends AuthSession> getSessionType();

    CestzamSession processAuthSession(CestzamSession cestzamSession,
                                      Map<String, String> parameters) throws CestzamClientError;

}
