package be.valuya.cestzam.core.service;

import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.session.CestzamSession;

import java.util.Map;

public interface CestzamServiceProvider {

    Class<? extends ServiceProviderSession> getSessionType();

    CestzamSession initSession(CestzamSession cestzamSession);

    CestzamSession handleAuthCompletion(CestzamSession cestzamSession);

    CestzamSession processSession(CestzamSession cestzamSession, Map<String, String> parameters) throws CestzamClientError;


}
